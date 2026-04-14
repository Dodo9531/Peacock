package org.example;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Main {
    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("Для использования вызовите: java -jar target/Peacock-1.0-SNAPSHOT.jar *Путь к файлу*");
            return;
        }

        long startTime = System.currentTimeMillis();
        String inputFilePath = args[0];
        String outputFilePath = "output.txt";

        try {
            processFile(inputFilePath, outputFilePath);
            long endTime = System.currentTimeMillis();
            System.out.println("Время выполнения: " + (endTime - startTime) + " ms");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Обработка файла
     * @param inputPath Путь к файлу
     * @param outputPath Путь куда создать файл с выводом
     * @throws IOException IO
     */

    private static void processFile(String inputPath, String outputPath) throws IOException {
        List<String> uniqueLines = new ArrayList<>();
        Set<String> seenLines = new HashSet<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(inputPath))) { // чтение файла и проверка уникальности строк
            String line;
            while ((line = reader.readLine()) != null) {
                if (isValidLine(line) && !seenLines.contains(line)) {
                    uniqueLines.add(line);
                    seenLines.add(line);
                }
            }
        }

        int n = uniqueLines.size();
        UnionFind uf = new UnionFind(n);

        List<Map<String, Integer>> columnMaps = new ArrayList<>();

        for (int i = 0; i < n; i++) { //проходимся по уникальным не пустым строкам
            String[] parts = uniqueLines.get(i).split(";", -1);
            for (int col = 0; col < parts.length; col++) { // проходимся по каждому значению в каждом столбце
                String val = parts[col];
                if (val.isEmpty() || val.equals("\"\"")) continue;

                while (columnMaps.size() <= col) { //создаём хэшмапу в лист на каждый столбец
                    columnMaps.add(new HashMap<>());
                }

                Map<String, Integer> currentColumnMap = columnMaps.get(col);
                Integer existingRowIdx = currentColumnMap.get(val);
                if (existingRowIdx != null) { // если есть в хэшмапе(столбце) такое значение то объединяем строки в группу
                    uf.union(i, existingRowIdx);
                } else { // если нет то добавляем как первое вхождения значения в этом столбце
                    currentColumnMap.put(val, i);
                }
            }
        }

        Map<Integer, List<Integer>> groupsMap = new HashMap<>(); // заполняем мапу в которой будут ключём номер строки а значением лист с строками этой группы
        for (int i = 0; i < n; i++) {
            int root = uf.find(i);
            groupsMap.computeIfAbsent(root, k -> new ArrayList<>()).add(i);
        }

        List<List<Integer>> sortedGroups = new ArrayList<>(groupsMap.values()); //создаём лист в котором листы хранят номера строк одной группы, каждый лист это отдельная группа
        sortedGroups.sort((g1, g2) -> Integer.compare(g2.size(), g1.size()));

        long largeGroupsCount = sortedGroups.stream().filter(g -> g.size() > 1).count();

        try (PrintWriter writer = new PrintWriter(new BufferedWriter(new FileWriter(outputPath)))) {
            writer.println("Количество групп с более чем одним элементом: " + largeGroupsCount);
            int groupNum = 1;
            for (List<Integer> group : sortedGroups) {
                writer.println("Группа " + groupNum++);
                for (int idx : group) {
                    writer.println(uniqueLines.get(idx));
                }
                writer.println();
            }
        }

        System.out.println("Количество групп с более чем одним элементом: " + largeGroupsCount);
    }

    /**
     * Проверка валидности строки
     * @param line строка
     * @return true/false
     */

    private static boolean isValidLine(String line) {
        if (line == null || line.isEmpty()) return false;
        String[] parts = line.split(";", -1);
        for (String part : parts) {
            int quoteCount = 0;
            for (int i = 0; i < part.length(); i++) {
                if (part.charAt(i) == '"') quoteCount++;
            }
            if (quoteCount > 0) {
                if (quoteCount != 2 || !part.startsWith("\"") || !part.endsWith("\"")) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Класс реализующий алгоритм UnionFind
     */

    static class UnionFind {
        int[] parent;
        int[] rank;

        /**
         * Конструктор, по умолчанию ставит родителем самого себя для каждого числа
         * @param n кол-во потенциальных групп в нашем случае кол-во строк
         */
        public UnionFind(int n) {
            parent = new int[n];
            rank = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i;
            }
        }

        /**
         * Рекурсивынй поиск корня через родителя
         * @param i число корень которого ищется
         * @return корень
         */

        public int find(int i) {
            if (parent[i] == i) return i;
            return parent[i] = find(parent[i]);
        }

        /**
         * Объединение групп A и B посредством присоединения одной группы к корню другой
         * @param i номер строки A
         * @param j номер строки B
         */
        public void union(int i, int j) {
            int rootI = find(i);
            int rootJ = find(j);
            if (rootI != rootJ) {
                if (rank[rootI] < rank[rootJ]) {
                    parent[rootI] = rootJ;
                } else if (rank[rootI] > rank[rootJ]) {
                    parent[rootJ] = rootI;
                } else {
                    parent[rootI] = rootJ;
                    rank[rootJ]++;
                }
            }
        }
    }
}