import java.io.Serializable;
import java.util.Date;

/**
 * 打卡记录（用于历史数据可视化）
 */
public class DataRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    private String date;        // 日期（yyyy-MM-dd）
    private int totalHabits;    // 当日总习惯数
    private int checkedHabits;  // 当日打卡数
    private int totalTodos;     // 当日总待办数
    private int completedTodos; // 当日完成待办数

    public DataRecord(String date, int totalHabits, int checkedHabits, int totalTodos, int completedTodos) {
        this.date = date;
        this.totalHabits = totalHabits;
        this.checkedHabits = checkedHabits;
        this.totalTodos = totalTodos;
        this.completedTodos = completedTodos;
    }

    // Getter
    public String getDate() { return date; }
    public int getTotalHabits() { return totalHabits; }
    public int getCheckedHabits() { return checkedHabits; }
    public int getTotalTodos() { return totalTodos; }
    public int getCompletedTodos() { return completedTodos; }
}