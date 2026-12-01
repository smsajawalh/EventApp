package com.example.eventapp.utils;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.graphics.PointF;
import android.graphics.pdf.PdfRenderer;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.core.content.FileProvider;

import com.example.eventapp.R;
import com.google.android.material.button.MaterialButton;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

public class PdfViewerHelper {

    public static void openDocumentationPdf(Context context) {
        if (context == null) return;

        File pdfFile = preparePdfFromResources(context);

        if (pdfFile != null && pdfFile.exists() && pdfFile.length() > 0) {
            showInAppPdfViewer(context, pdfFile);
        } else {
            showInAppDocumentationDialog(context);
        }
    }

    private static File preparePdfFromResources(Context context) {
        try {
            File cacheFile = new File(context.getCacheDir(), "Documentation.pdf");
            InputStream inputStream = null;

            try {
                inputStream = context.getAssets().open("Documentation.pdf");
            } catch (Exception ignored) {}

            if (inputStream == null) {
                try {
                    inputStream = context.getAssets().open("documentation.pdf");
                } catch (Exception ignored) {}
            }

            if (inputStream == null) {
                int rawId = context.getResources().getIdentifier("documentation_guide", "raw", context.getPackageName());
                if (rawId == 0) {
                    rawId = context.getResources().getIdentifier("documentation", "raw", context.getPackageName());
                }
                if (rawId != 0) {
                    inputStream = context.getResources().openRawResource(rawId);
                }
            }

            if (inputStream != null) {
                try (OutputStream outputStream = new FileOutputStream(cacheFile)) {
                    byte[] buffer = new byte[8192];
                    int read;
                    while ((read = inputStream.read(buffer)) != -1) {
                        outputStream.write(buffer, 0, read);
                    }
                    outputStream.flush();
                }
                return cacheFile;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private static void showInAppPdfViewer(Context context, File pdfFile) {
        try {
            ParcelFileDescriptor fileDescriptor = ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY);
            PdfRenderer pdfRenderer = new PdfRenderer(fileDescriptor);

            int pageCount = pdfRenderer.getPageCount();
            if (pageCount <= 0) {
                pdfRenderer.close();
                fileDescriptor.close();
                showInAppDocumentationDialog(context);
                return;
            }

            View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_pdf_viewer, null);
            ImageView ivPdfPage = dialogView.findViewById(R.id.ivPdfPage);
            TextView tvPdfPageIndicator = dialogView.findViewById(R.id.tvPdfPageIndicator);
            MaterialButton btnPrevPdfPage = dialogView.findViewById(R.id.btnPrevPdfPage);
            MaterialButton btnNextPdfPage = dialogView.findViewById(R.id.btnNextPdfPage);
            MaterialButton btnClosePdf = dialogView.findViewById(R.id.btnClosePdf);
            ImageView btnOpenExternalPdf = dialogView.findViewById(R.id.btnOpenExternalPdf);
            ImageView btnZoomIn = dialogView.findViewById(R.id.btnZoomIn);
            ImageView btnZoomOut = dialogView.findViewById(R.id.btnZoomOut);

            final int[] currentPage = {0};
            final Matrix matrix = new Matrix();
            final float[] currentScale = {1.0f};

            // Touch & Zoom Gesture Controller
            PdfMatrixZoomController zoomController = new PdfMatrixZoomController(ivPdfPage);

            Runnable renderCurrentPage = () -> {
                try {
                    PdfRenderer.Page page = pdfRenderer.openPage(currentPage[0]);
                    int width = page.getWidth() * 2;
                    int height = page.getHeight() * 2;
                    Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
                    page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
                    page.close();

                    ivPdfPage.setImageBitmap(bitmap);
                    tvPdfPageIndicator.setText("Page " + (currentPage[0] + 1) + " of " + pageCount);

                    btnPrevPdfPage.setEnabled(currentPage[0] > 0);
                    btnNextPdfPage.setEnabled(currentPage[0] < pageCount - 1);

                    // Reset Matrix scale for new page fit-center
                    zoomController.resetZoom(bitmap.getWidth(), bitmap.getHeight());

                } catch (Exception e) {
                    Toast.makeText(context, "Error rendering page: " + e.getLocalizedMessage(), Toast.LENGTH_SHORT).show();
                }
            };

            renderCurrentPage.run();

            if (btnZoomIn != null) {
                btnZoomIn.setOnClickListener(v -> zoomController.zoomBy(1.3f));
            }

            if (btnZoomOut != null) {
                btnZoomOut.setOnClickListener(v -> zoomController.zoomBy(0.75f));
            }

            btnPrevPdfPage.setOnClickListener(v -> {
                if (currentPage[0] > 0) {
                    currentPage[0]--;
                    renderCurrentPage.run();
                }
            });

            btnNextPdfPage.setOnClickListener(v -> {
                if (currentPage[0] < pageCount - 1) {
                    currentPage[0]++;
                    renderCurrentPage.run();
                }
            });

            if (btnOpenExternalPdf != null) {
                btnOpenExternalPdf.setOnClickListener(v -> {
                    try {
                        Uri pdfUri = FileProvider.getUriForFile(context, context.getPackageName() + ".fileprovider", pdfFile);
                        Intent intent = new Intent(Intent.ACTION_VIEW);
                        intent.setDataAndType(pdfUri, "application/pdf");
                        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        context.startActivity(Intent.createChooser(intent, "Open in External PDF Reader"));
                    } catch (Exception e) {
                        Toast.makeText(context, "No external PDF viewer app installed", Toast.LENGTH_SHORT).show();
                    }
                });
            }

            AlertDialog dialog = new AlertDialog.Builder(context, android.R.style.Theme_Black_NoTitleBar_Fullscreen)
                    .setView(dialogView)
                    .setCancelable(true)
                    .create();

            if (btnClosePdf != null) {
                btnClosePdf.setOnClickListener(v -> dialog.dismiss());
            }

            dialog.setOnDismissListener(d -> {
                try {
                    pdfRenderer.close();
                    fileDescriptor.close();
                } catch (Exception ignored) {}
            });

            dialog.show();
            ActivityLogger.logAction(context, "Opened Documentation PDF Guide", "SETTINGS");

        } catch (Exception e) {
            showInAppDocumentationDialog(context);
        }
    }

    public static void showInAppDocumentationDialog(Context context) {
        String guideText = "🎪 EVENTAPP SYSTEM DOCUMENTATION\n"
                + "======================================\n\n"
                + "1. 🎪 EVENT DASHBOARD:\n"
                + "   - Create, Edit, & Delete Event Schedules.\n"
                + "   - Chain Date & Time Pickers for accurate timing.\n\n"
                + "2. 📋 TASK TRACKER:\n"
                + "   - Assign TODO, IN PROGRESS, and DONE tasks.\n"
                + "   - Quick single-tap status toggle.\n\n"
                + "3. 💰 CONTRIBUTIONS LEDGER:\n"
                + "   - Record payment amounts, currency (PKR/USD), and contacts.\n"
                + "   - Single-tap payment verification workflow.\n\n"
                + "4. 📦 RESOURCE INVENTORY:\n"
                + "   - Track item quantities, units (pcs, kg), and vendors.\n"
                + "   - Toggle resource status (NEEDED vs PROVIDED).\n\n"
                + "5. 📸 MEDIA VAULT & GALLERY:\n"
                + "   - Pick photos and videos from gallery.\n"
                + "   - Full-screen photo viewer & live video player.\n"
                + "   - Private app storage offline media caching.\n\n"
                + "6. 📜 ACTIVITIES TIMELINE:\n"
                + "   - Real-time logging of all user actions with timestamps.\n\n"
                + "7. ⚙️ SETTINGS & SERVER CONFIG:\n"
                + "   - Dynamically update server IP & port without re-login.\n"
                + "   - Dynamic dark theme toggle & account controls.";

        new AlertDialog.Builder(context)
                .setTitle("EventApp Documentation Guide")
                .setMessage(guideText)
                .setPositiveButton("Close Guide", null)
                .show();
    }

    // Custom Pinch-to-Zoom, Pan/Scroll & Double Tap Touch Controller
    private static class PdfMatrixZoomController implements View.OnTouchListener {
        private static final int NONE = 0;
        private static final int DRAG = 1;
        private static final int ZOOM = 2;

        private int mode = NONE;
        private final Matrix matrix = new Matrix();
        private final Matrix savedMatrix = new Matrix();
        private final PointF start = new PointF();
        private final PointF mid = new PointF();
        private float oldDist = 1f;

        private final ImageView imageView;
        private final GestureDetector gestureDetector;
        private float currentScale = 1.0f;
        private int imgWidth = 0;
        private int imgHeight = 0;

        public PdfMatrixZoomController(ImageView imageView) {
            this.imageView = imageView;
            this.imageView.setOnTouchListener(this);
            this.gestureDetector = new GestureDetector(imageView.getContext(), new GestureDetector.SimpleOnGestureListener() {
                @Override
                public boolean onDoubleTap(MotionEvent e) {
                    if (currentScale > 1.2f) {
                        resetZoom(imgWidth, imgHeight);
                    } else {
                        zoomTo(2.5f, e.getX(), e.getY());
                    }
                    return true;
                }
            });
        }

        public void resetZoom(int width, int height) {
            this.imgWidth = width;
            this.imgHeight = height;
            this.currentScale = 1.0f;
            this.mode = NONE;

            if (imageView.getWidth() > 0 && imageView.getHeight() > 0 && width > 0 && height > 0) {
                float scaleX = (float) imageView.getWidth() / width;
                float scaleY = (float) imageView.getHeight() / height;
                float scale = Math.min(scaleX, scaleY);

                matrix.reset();
                matrix.postScale(scale, scale);
                matrix.postTranslate((imageView.getWidth() - width * scale) / 2f, (imageView.getHeight() - height * scale) / 2f);
                imageView.setImageMatrix(matrix);
            }
        }

        public void zoomBy(float factor) {
            float targetScale = currentScale * factor;
            if (targetScale < 0.8f) targetScale = 0.8f;
            if (targetScale > 4.5f) targetScale = 4.5f;

            float scaleRatio = targetScale / currentScale;
            currentScale = targetScale;

            matrix.postScale(scaleRatio, scaleRatio, imageView.getWidth() / 2f, imageView.getHeight() / 2f);
            imageView.setImageMatrix(matrix);
        }

        public void zoomTo(float targetScale, float pivotX, float pivotY) {
            float scaleRatio = targetScale / currentScale;
            currentScale = targetScale;
            matrix.postScale(scaleRatio, scaleRatio, pivotX, pivotY);
            imageView.setImageMatrix(matrix);
        }

        @Override
        public boolean onTouch(View v, MotionEvent event) {
            gestureDetector.onTouchEvent(event);

            switch (event.getAction() & MotionEvent.ACTION_MASK) {
                case MotionEvent.ACTION_DOWN:
                    savedMatrix.set(matrix);
                    start.set(event.getX(), event.getY());
                    mode = DRAG;
                    break;

                case MotionEvent.ACTION_POINTER_DOWN:
                    oldDist = spacing(event);
                    if (oldDist > 10f) {
                        savedMatrix.set(matrix);
                        midPoint(mid, event);
                        mode = ZOOM;
                    }
                    break;

                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_POINTER_UP:
                    mode = NONE;
                    break;

                case MotionEvent.ACTION_MOVE:
                    if (mode == DRAG) {
                        matrix.set(savedMatrix);
                        matrix.postTranslate(event.getX() - start.x, event.getY() - start.y);
                    } else if (mode == ZOOM) {
                        float newDist = spacing(event);
                        if (newDist > 10f) {
                            matrix.set(savedMatrix);
                            float scale = newDist / oldDist;
                            matrix.postScale(scale, scale, mid.x, mid.y);
                        }
                    }
                    break;
            }

            imageView.setImageMatrix(matrix);
            return true;
        }

        private float spacing(MotionEvent event) {
            if (event.getPointerCount() < 2) return 1f;
            float x = event.getX(0) - event.getX(1);
            float y = event.getY(0) - event.getY(1);
            return (float) Math.sqrt(x * x + y * y);
        }

        private void midPoint(PointF point, MotionEvent event) {
            if (event.getPointerCount() < 2) return;
            float x = event.getX(0) + event.getX(1);
            float y = event.getY(0) + event.getY(1);
            point.set(x / 2, y / 2);
        }
    }
}
