package tn.rnu.isi.silvercare;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;

import tn.rnu.isi.silvercare.model.Medication;

/**
 * BroadcastReceiver déclenché par AlarmManager à l'heure choisie (Atelier 5-1 & 5-2).
 * Fonctionne même lorsque l'application est fermée.
 * Crée le NotificationChannel requis sur Android 8.0+ (API 26+) et affiche la notification.
 */
public class MedicationReceiver extends BroadcastReceiver {

    public static final String CHANNEL_ID = "silvercare_medications_channel";
    private static final String CHANNEL_NAME = "Rappels de médicaments";
    private static final String CHANNEL_DESC = "Notifications quotidiennes pour la prise de médicaments";

    @Override
    public void onReceive(Context context, Intent intent) {
        long id = intent.getLongExtra(AlarmHelper.EXTRA_MED_ID, -1);
        String name = intent.getStringExtra(AlarmHelper.EXTRA_MED_NAME);
        String dose = intent.getStringExtra(AlarmHelper.EXTRA_MED_DOSE);
        int hour = intent.getIntExtra(AlarmHelper.EXTRA_MED_HOUR, 8);
        int minute = intent.getIntExtra(AlarmHelper.EXTRA_MED_MINUTE, 0);

        if (name == null) {
            name = "Médicament";
        }
        if (dose == null) {
            dose = "";
        }

        // 1. Créer le canal de notification pour Android 8.0+ (obligatoire sur API 27)
        createNotificationChannel(context);

        // 2. Action au clic sur la notification : ouvrir la liste des médicaments
        Intent openIntent = new Intent(context, MedicationsActivity.class);
        openIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent contentIntent = PendingIntent.getActivity(
                context,
                (int) id,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        // 3. Construire et afficher la notification
        String message = "Il est l'heure de prendre : " + name;
        if (!dose.isEmpty()) {
            message += " (" + dose + ")";
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Rappel médicament - SilverCare")
                .setContentText(message)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setAutoCancel(true)
                .setContentIntent(contentIntent);

        NotificationManager notificationManager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (notificationManager != null) {
            notificationManager.notify((int) id, builder.build());
        }

        // 4. Reprogrammer l'alarme pour le lendemain à la même heure
        if (id != -1) {
            Medication med = new Medication(id, name, dose, hour, minute);
            AlarmHelper.scheduleNextDayAlarm(context, med);
        }
    }

    private void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription(CHANNEL_DESC);
            channel.enableVibration(true);

            NotificationManager notificationManager =
                    (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }
}
