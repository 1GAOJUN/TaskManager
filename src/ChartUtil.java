import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.data.category.DefaultCategoryDataset;

import java.awt.*;
import java.util.List;

/**
 * 数据可视化图表工具
 */
public class ChartUtil {

    // 创建习惯打卡完成率柱状图
    public static ChartPanel createHabitCompletionChart(List<DataRecord> records) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        // 填充数据
        for (DataRecord record : records) {
            int completionRate = record.getTotalHabits() == 0 ? 0 :
                    (record.getCheckedHabits() * 100) / record.getTotalHabits();
            dataset.addValue(completionRate, "打卡完成率(%)", record.getDate());
        }

        // 创建图表
        JFreeChart chart = ChartFactory.createBarChart(
                "每日习惯打卡完成率",  // 标题
                "日期",                // X轴标签
                "完成率(%)",           // Y轴标签
                dataset,               // 数据
                PlotOrientation.VERTICAL,
                true, true, false
        );

        // 美化图表
        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(Color.LIGHT_GRAY);

        // Y轴限制0-100
        NumberAxis rangeAxis = (NumberAxis) plot.getRangeAxis();
        rangeAxis.setRange(0, 100);

        // 柱子颜色
        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setSeriesPaint(0, new Color(33, 150, 243));

        // X轴标签旋转
        CategoryAxis domainAxis = plot.getDomainAxis();
        domainAxis.setLabelAngle(Math.toRadians(-45));

        return new ChartPanel(chart);
    }

    // 创建待办完成率柱状图
    public static ChartPanel createTodoCompletionChart(List<DataRecord> records) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        // 填充数据
        for (DataRecord record : records) {
            int completionRate = record.getTotalTodos() == 0 ? 0 :
                    (record.getCompletedTodos() * 100) / record.getTotalTodos();
            dataset.addValue(completionRate, "待办完成率(%)", record.getDate());
        }

        // 创建图表
        JFreeChart chart = ChartFactory.createBarChart(
                "每日待办完成率",  // 标题
                "日期",            // X轴标签
                "完成率(%)",       // Y轴标签
                dataset,           // 数据
                PlotOrientation.VERTICAL,
                true, true, false
        );

        // 美化图表
        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(Color.LIGHT_GRAY);

        // Y轴限制0-100
        NumberAxis rangeAxis = (NumberAxis) plot.getRangeAxis();
        rangeAxis.setRange(0, 100);

        // 柱子颜色
        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setSeriesPaint(0, new Color(76, 175, 80));

        // X轴标签旋转
        CategoryAxis domainAxis = plot.getDomainAxis();
        domainAxis.setLabelAngle(Math.toRadians(-45));

        return new ChartPanel(chart);
    }
}
