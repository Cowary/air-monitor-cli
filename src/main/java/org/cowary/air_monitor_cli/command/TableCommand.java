package org.cowary.air_monitor_cli.command;

import de.vandermeer.asciitable.AsciiTable;
import de.vandermeer.skb.interfaces.transformers.textformat.TextAlignment;
import jakarta.inject.Singleton;
import lombok.AllArgsConstructor;
import lombok.Data;
import picocli.CommandLine.Command;

import java.util.ArrayList;
import java.util.List;

@Command(name = "table", description = "Display data in a beautiful table")
@Singleton
public class TableCommand implements Runnable {

    @Override
    public void run() {
        displayAgentsTable();
    }

    private void displayAgentsTable() {
        // Создаем ColorScheme для цветов
//        Help.ColorScheme colorScheme = Help.defaultColorScheme(Ansi.AUTO);
//
//
//        // Создаем таблицу с колонками
//        TextTable table = TextTable.forColumns(colorScheme,
//                new Help.Column(4, 1, Column.Overflow.WRAP),    // # - номер
//                new Help.Column(12, 1, Column.Overflow.WRAP),   // ID
//                new Column(25, 1, Column.Overflow.WRAP),   // Name
//                new Column(15, 1, Column.Overflow.WRAP),   // Status
//                new Column(20, 1, Column.Overflow.WRAP)    // Last Seen
//        );
//
//        // Добавляем заголовки
//        table.addRowValues("---", "-----------", "------------------------", "--------------", "------------------");
//        table.addRowValues("#", "ID", "Name", "Status", "Last Seen");
//        table.addEmptyRow();
//
//        // Добавляем данные
//        table.addRowValues("---", "-----------", "------------------------", "--------------", "------------------");
//        table.addRowValues("1", "agent-001", "web-server-01", "ONLINE", "2024-01-03 14:30:22");
//        table.addRowValues("2", "agent-002", "db-server-01", "ONLINE", "2024-01-03 14:29:45");
//        table.addRowValues("3", "agent-003", "cache-server", "OFFLINE", "2024-01-03 12:15:33");
//        table.addRowValues("4", "agent-004", "worker-node", "MAINTENANCE", "2024-01-03 10:00:00");
//        table.addRowValues("---", "-----------", "------------------------", "--------------", "------------------");
//        table.setAdjustLineBreaksForWideCJKCharacters(true);
//
//
//        // Настраиваем разделители
////        table.se
////        table.setCellSeparator("│");
////        table.setHeaderSeparator("─");
////        table.setRowSeparator("─");
////        table.setIntersection("┼");
//
//        // Выводим заголовок таблицы
//        System.out.println(Ansi.AUTO.string("@|bold,fg(cyan) Available Agents|@"));
//        System.out.println();
//
//        // Выводим таблицу
//        System.out.println(table.toString());
        List<BodyMassIndex> bodyMassIndices = new ArrayList<>();
        bodyMassIndices.add(new BodyMassIndex("Tom", 1.8, 80));
        bodyMassIndices.add(new BodyMassIndex("Elton", 1.9, 90));
        bodyMassIndices.add(new BodyMassIndex("Harry", 1.9, 90));
        bodyMassIndices.add(new BodyMassIndex("Hannah", 1.9, 90));

        AsciiTable asciiTable = new AsciiTable();
        asciiTable.addRule();
        asciiTable.addRow("Name", "Height", "Weight", "BMI");
        asciiTable.addRule();
        for (BodyMassIndex bodyMassIndex : bodyMassIndices) {
            asciiTable.addRow(bodyMassIndex.getName(), bodyMassIndex.getHeight(), bodyMassIndex.getWeight(), bodyMassIndex.calculate());
            asciiTable.addRule();
        }
        asciiTable.setTextAlignment(TextAlignment.CENTER);
        String render = asciiTable.render();
        System.out.println(render);
    }

    @AllArgsConstructor
    @Data
    static class BodyMassIndex {
        private String name;
        private double height;
        private double weight;

        // constructor, getters and setters

        double calculate() {
//            double bmi = weight / (height * height);
//            String formattedBmi = String.format("%.2f", bmi);
//            return Double.parseDouble(formattedBmi);
            return 2L;
        }
    }
}
