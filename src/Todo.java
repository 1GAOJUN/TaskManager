import java.io.Serializable;
import java.util.Date;

/**
 * 待办事项实体类
 */
public class Todo implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Priority { HIGH, MID, LOW } // 优先级

    private String content;     // 待办内容
    private Priority priority;  // 优先级
    private Date deadline;      // 截止时间
    private boolean isCompleted;// 是否完成
    private Date createTime;    // 创建时间

    // 构造方法
    public Todo(String content, Priority priority, Date deadline) {
        this.content = content;
        this.priority = priority;
        this.deadline = deadline;
        this.isCompleted = false;
        this.createTime = new Date();
    }

    // Getter & Setter
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }
    public Date getDeadline() { return deadline; }
    public void setDeadline(Date deadline) { this.deadline = deadline; }
    public boolean isCompleted() { return isCompleted; }
    public void setCompleted(boolean completed) { isCompleted = completed; }
    public Date getCreateTime() { return createTime; }
}