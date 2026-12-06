package ru.raspisanie.eightv;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class ScheduleWidgetProvider extends AppWidgetProvider {
    private static final String[][][] LESSONS = new String[][][] {
        {
            {"08:15", "Разговоры о важном"},
            {"08:55", "Алгебра"},
            {"09:50", "История"},
            {"11:05", "География"},
            {"11:50", "Англ. яз."},
            {"13:15", "Химия"},
            {"14:05", "Физкультура"}
        },
        {
            {"08:15", "Геометрия"},
            {"09:00", "УК «Севастополеведение»"},
            {"10:15", "Биология"},
            {"11:10", "Литература"},
            {"12:10", "Физика"},
            {"12:35", "Англ. яз."},
            {"13:25", "Литература"}
        },
        {
            {"08:15", "Химия"},
            {"09:00", "Алгебра"},
            {"10:15", "Физкультура"},
            {"11:10", "Русский язык"},
            {"12:10", "Вероятность и статистика"},
            {"12:35", "Русский язык"},
            {"13:25", "Черчение"}
        },
        {
            {"08:15", "Россия-мои горизонты"},
            {"08:55", "Физика"},
            {"09:50", "История"},
            {"11:05", "Геометрия"},
            {"11:50", "География"},
            {"12:10", "Англ. яз."},
            {"13:15", "Музыка"}
        },
        {
            {"08:15", "Биология"},
            {"09:00", "Алгебра"},
            {"10:15", "Труд (технология)"},
            {"11:10", "История"},
            {"12:10", "ОБЗР"}
        }
    };
    private static final String[] DAY_NAMES = {"Понедельник", "Вторник", "Среда", "Четверг", "Пятница"};

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        for (int id : ids) updateOne(context, manager, id);
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        String action = intent.getAction();
        if (Intent.ACTION_DATE_CHANGED.equals(action)
                || Intent.ACTION_TIME_CHANGED.equals(action)
                || Intent.ACTION_TIMEZONE_CHANGED.equals(action)) {
            AppWidgetManager manager = AppWidgetManager.getInstance(context);
            int[] ids = manager.getAppWidgetIds(new ComponentName(context, ScheduleWidgetProvider.class));
            for (int id : ids) updateOne(context, manager, id);
        }
    }

    private void updateOne(Context context, AppWidgetManager manager, int id) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.schedule_widget);
        Calendar cal = Calendar.getInstance();
        int dow = cal.get(Calendar.DAY_OF_WEEK);
        int index = dow - Calendar.MONDAY;
        if (dow == Calendar.SUNDAY) {
            index = 0;
            cal.add(Calendar.DAY_OF_YEAR, 1);
        }
        views.setTextViewText(R.id.widgetDate,
                new SimpleDateFormat("d MMMM", new Locale("ru")).format(cal.getTime()));

        if (index < 0 || index > 4) {
            views.setTextViewText(R.id.widgetDay, "Суббота");
            views.setTextViewText(R.id.widgetLessons, "Сегодня выходной\nОтдыхай и набирайся сил ☀");
        } else {
            views.setTextViewText(R.id.widgetDay, DAY_NAMES[index]);
            StringBuilder text = new StringBuilder();
            for (int i = 0; i < LESSONS[index].length; i++) {
                if (i > 0) text.append("\n");
                text.append(LESSONS[index][i][0]).append("   ").append(LESSONS[index][i][1]);
            }
            views.setTextViewText(R.id.widgetLessons, text.toString());
        }

        Intent open = new Intent(context, MainActivity.class);
        PendingIntent pending = PendingIntent.getActivity(context, 0, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        views.setOnClickPendingIntent(R.id.widgetRoot, pending);
        manager.updateAppWidget(id, views);
    }
}
