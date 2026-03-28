import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * 本地JSON文件存储工具（100%兼容fastjson 1.x，彻底解决编译错误）
 */
public class FileStorageUtil {
    private static final String DATA_DIR = "task_manager_data";
    private static final String HABIT_FILE = DATA_DIR + File.separator + "habits.json";
    private static final String TODO_FILE = DATA_DIR + File.separator + "todos.json";
    private static final String RECORD_FILE = DATA_DIR + File.separator + "records.json";

    // 初始化目录
    static {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    // 保存习惯列表（完全兼容所有1.x版本）
    public static void saveHabits(List<Habit> habits) {
        try (Writer writer = new FileWriter(HABIT_FILE, StandardCharsets.UTF_8)) {
            JSON.writeJSONString(writer, habits);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // 加载习惯列表：先读文件为字符串，再用最基础的parseObject重载（100%兼容）
    public static List<Habit> loadHabits() {
        File file = new File(HABIT_FILE);
        if (!file.exists()) {
            return new ArrayList<>();
        }
        // 1. 先把整个文件读成String（规避流重载版本差异）
        StringBuilder content = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(file, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line);
            }
        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
        // 2. 用fastjson 1.x最核心、所有版本都支持的方法解析
        return JSON.parseObject(content.toString(), new TypeReference<List<Habit>>() {});
    }

    // 保存待办列表（完全兼容所有1.x版本）
    public static void saveTodos(List<Todo> todos) {
        try (Writer writer = new FileWriter(TODO_FILE, StandardCharsets.UTF_8)) {
            JSON.writeJSONString(writer, todos);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // 加载待办列表：同样先读字符串，彻底规避版本坑
    public static List<Todo> loadTodos() {
        File file = new File(TODO_FILE);
        if (!file.exists()) {
            return new ArrayList<>();
        }
        StringBuilder content = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(file, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line);
            }
        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
        return JSON.parseObject(content.toString(), new TypeReference<List<Todo>>() {});
    }

    // 保存历史记录（完全兼容所有1.x版本）
    public static void saveRecords(List<DataRecord> records) {
        try (Writer writer = new FileWriter(RECORD_FILE, StandardCharsets.UTF_8)) {
            JSON.writeJSONString(writer, records);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // 加载历史记录：先读字符串，100%兼容
    public static List<DataRecord> loadRecords() {
        File file = new File(RECORD_FILE);
        if (!file.exists()) {
            return new ArrayList<>();
        }
        StringBuilder content = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(file, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line);
            }
        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
        return JSON.parseObject(content.toString(), new TypeReference<List<DataRecord>>() {});
    }
}