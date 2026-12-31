package tn.rnu.isi.silvercare;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import java.util.Calendar;

import tn.rnu.isi.silvercare.model.Medication;

/**
 * Classe utilitaire pour programmer, mettre à jour et annuler les alarmes de médicaments.
 * Utilise AlarmManager + PendingIntent + BroadcastReceiver.
 *
 * Note : sur Android 8.1 (API 27), setExactAndAllowWhileIdle() garantit que le rappel
 * se déclenche à l'heure exacte même si l'application est fermée ou en veille.
 * Le BroadcastReceiver reprogramme ensuite l'alarme pour le lendemain (rappel quotidien).
 */
public class AlarmHelper {

    public static final String EXTRA_MED_ID = "med_id";
    public static final String EXTRA_MED_NAME = "med_name";
    public static final String EXTRA_MED_DOSE = "med_dose";
    public static final String EXTRA_MED_HOUR = "med_hour";
    public static final String EXTRA_MED_MINUTE = "med_minute";

    /**
     * Programme (ou met à jour) une alarme quotidienne pour un médicament.
     */
    public static void scheduleAlarm(Context context, Medication med) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) {
            return;
        }

        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, med.getHour());
        calendar.set(Calendar.MINUTE, med.getMinute());
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        // Si l'heure choisie est déjà passée aujourd'hui, programmer pour demain
        if (calendar.getTimeInMillis() <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1);
        }

        PendingIntent pendingIntent = buildPendingIntent(context, med);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.getTimeInMillis(),
                    pendingIntent
            );
        } else {
            alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    calendar.getTimeInMillis(),
                    pendingIntent
            );
        }
    }

    /**
     * Reprogramme explicitement l'alarme pour le lendemain à la même heure
     * (appelé depuis MedicationReceiver après l'affichage de la notification).
     */
    public static void scheduleNextDayAlarm(Context context, Medication med) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) {
            return;
        }

        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_YEAR, 1);
        calendar.set(Calendar.HOUR_OF_DAY, med.getHour());
        calendar.set(Calendar.MINUTE, med.getMinute());
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        PendingIntent pendingIntent = buildPendingIntent(context, med);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.getTimeInMillis(),
                    pendingIntent
            );
        } else {
            alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    calendar.getTimeInMillis(),
                    pendingIntent
            );
        }
    }

    /**
     * Annule l'alarme associée à un médicament (utilisé lors de la suppression).
     */
    public static void cancelAlarm(Context context, long medicationId) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) {
            return;
        }

        Intent intent = new Intent(context, MedicationReceiver.class);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                (int) medicationId,
                intent,
                flags
        );
        alarmManager.cancel(pendingIntent);
        pendingIntent.cancel();
    }

    private static PendingIntent buildPendingIntent(Context context, Medication med) {
        Intent intent = new Intent(context, MedicationReceiver.class);
        intent.putExtra(EXTRA_MED_ID, med.getId());
        intent.putExtra(EXTRA_MED_NAME, med.getName());
        intent.putExtra(EXTRA_MED_DOSE, med.getDose());
        intent.putExtra(EXTRA_MED_HOUR, med.getHour());
        intent.putExtra(EXTRA_MED_MINUTE, med.getMinute());

        // Utilise l'ID du médicament comme requestCode unique :
        // modifier le même médicament remplace automatiquement son alarme précédente.
        int flags = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
        return PendingIntent.getBroadcast(context, (int) med.getId(), intent, flags);
    }
}
