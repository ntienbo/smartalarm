package com.example.smartalarm.model;

public class AlarmModel {
    private int id;
    private int hour;
    private int minute;
    private String label;
    private boolean isActive;
    private String repeatDays;
    private String ringtoneUri;
    private int volume;
    private boolean hasMathChallenge;

    public AlarmModel() {}

    public AlarmModel(int hour, int minute, String label) {
        this.hour = hour;
        this.minute = minute;
        this.label = label;
        this.isActive = true;
        this.volume = 50;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getHour() { return hour; }
    public void setHour(int hour) { this.hour = hour; }

    public int getMinute() { return minute; }
    public void setMinute(int minute) { this.minute = minute; }

    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public String getRepeatDays() { return repeatDays; }
    public void setRepeatDays(String repeatDays) { this.repeatDays = repeatDays; }

    public String getRingtoneUri() { return ringtoneUri; }
    public void setRingtoneUri(String ringtoneUri) { this.ringtoneUri = ringtoneUri; }

    public int getVolume() { return volume; }
    public void setVolume(int volume) { this.volume = volume; }

    public boolean isHasMathChallenge() { return hasMathChallenge; }
    public void setHasMathChallenge(boolean hasMathChallenge) { this.hasMathChallenge = hasMathChallenge; }

    public String getTimeString() {
        return String.format("%02d:%02d", hour, minute);
    }
}
