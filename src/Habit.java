import java.io.Serializable;

/**
 * 习惯实体类（无时间字段，仅保留核心）
 */
public class Habit implements Serializable {
    private static final long serialVersionUID = 1L;

    private String name;          // 习惯名称
    private boolean checked;      // 是否打卡
    private int continuousDays;   // 连续打卡天数
    private long lastCheckDate;   // 最后打卡日期（用于跨天重置）

    // 仅保留名称的构造方法
    public Habit(String name) {
        this.name = name;
        this.checked = false;
        this.continuousDays = 0;
        this.lastCheckDate = System.currentTimeMillis() / (1000 * 60 * 60 * 24);
    }

    // Getter & Setter
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isChecked() {
        return checked;
    }

    public void setChecked(boolean checked) {
        this.checked = checked;
    }

    public int getContinuousDays() {
        return continuousDays;
    }

    public void setContinuousDays(int continuousDays) {
        this.continuousDays = continuousDays;
    }

    public long getLastCheckDate() {
        return lastCheckDate;
    }

    public void setLastCheckDate(long lastCheckDate) {
        this.lastCheckDate = lastCheckDate;
    }
}