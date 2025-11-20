package com.example.smartalarm.database;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "alarms")
public class AlarmEntity {

    @PrimaryKey(autoGenerate = true)
    private int id;

    @ColumnInfo(name = "hour")
    private int hour;

    @ColumnInfo(name = "minute")
    private int minute;

    @ColumnInfo(name = "label")
    private String label;

    @ColumnInfo(name = "is_active")
    private boolean isActive;

    @ColumnInfo(name = "repeat_days")
    private String repeatDays; // JSON string để lưu các ngày trong tuần

    @ColumnInfo(name = "ringtone_uri")
    private String ringtoneUri;

    @ColumnInfo(name = "volume")
    private int volume;

    @ColumnInfo(name = "has_math_challenge")
    private boolean hasMathChallenge;

    @ColumnInfo(name = "created_at")
    private long createdAt;

    // Constructor
    public AlarmEntity() {
        this.createdAt = System.currentTimeMillis();
        this.isActive = true;
        this.volume = 50;
        this.hasMathChallenge = false;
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

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
