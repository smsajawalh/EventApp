package com.example.eventapp.utils;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.widget.EditText;

import java.util.Calendar;
import java.util.Locale;

public class DateTimePickerHelper {

    public interface DateTimeSelectListener {
        void onDateTimeSelected(String formattedDateTime);
    }

    public static void showDateTimePicker(Context context, EditText targetEditText) {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(context,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    int hour = calendar.get(Calendar.HOUR_OF_DAY);
                    int minute = calendar.get(Calendar.MINUTE);

                    TimePickerDialog timePickerDialog = new TimePickerDialog(context,
                            (timeView, selectedHour, selectedMinute) -> {
                                String formattedDateTime = String.format(Locale.US,
                                        "%04d-%02d-%02d %02d:%02d:00",
                                        selectedYear, selectedMonth + 1, selectedDay, selectedHour, selectedMinute);
                                targetEditText.setText(formattedDateTime);
                            }, hour, minute, true);
                    timePickerDialog.show();
                }, year, month, day);

        datePickerDialog.show();
    }
}
