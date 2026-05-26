import java.sql.*;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws SQLException {
        Scanner scan = new Scanner(System.in);
        lab a = new lab();
        a.sozd();
        while (true) {
            System.out.println("Выберите действие");
            System.out.println("1.Заполнить массив");
            System.out.println("2.Вывести массив");
            System.out.println("3.Вывести массив в таблицу");
            System.out.println("4.Вывести таблицу в массив");
            System.out.println("5.Перемножить матрицы");
            System.out.println("6.Вывод всех таблиц");
            System.out.println("7.Вывод данных в excel");
            System.out.println("0.Завершение работы");
            int vib = scan.nextInt();
            if (vib == 1) a.create();
            if (vib == 2) a.viv();
            if (vib == 3) a.zap();
            if (vib == 0) break;
            if (vib == 4) a.otkr();
            if (vib == 5) a.peremn();
            if (vib == 6) a.tabli();
            if (vib == 7) a.exel();
        }
    }
}

class tabl {
    public int[][] tb1 = new int[7][7];
    public int[][] tb2 = new int[7][7];
}

class lab extends tabl {
    Scanner scan = new Scanner(System.in);
    String tablename;
    String tablename2;
    Statement stat;
    Connection conn;

    void sozd() throws SQLException {
        Scanner scan = new Scanner(System.in);
        String url = "jdbc:postgresql://localhost:5432/postgres";
        System.out.println("Введите название первой таблицы");
        tablename = scan.nextLine();
        System.out.println("Введите название второй таблицы");
        tablename2 = scan.nextLine();
        try {
            conn = DriverManager.getConnection(url, "postgres", "postgres");
            System.out.println("Подключение прошло успешно");
        } catch (SQLException e) {
            System.out.println("Не удалось подключиться к базе данных");
            System.out.println(e);
        }
        if (conn == null) System.out.println("Нет подключения к БД");
        stat = conn.createStatement();
    }

    void create() {
        System.out.println("Таблица 1");
        for (int i = 0; i < 7; i++)
            for (int j = 0; j < 7; j++) {
                System.out.println("Введите данные для " + (i + 1) + " строки " + (j + 1) + " Столбца");
                tb1[i][j] = scan.nextInt();
            }
        System.out.println("Таблица 2");
        for (int i = 0; i < 7; i++)
            for (int j = 0; j < 7; j++) {
                System.out.println("Введите данные для " + (i + 1) + " строки " + (j + 1) + " Столбца");
                tb2[i][j] = scan.nextInt();
            }
    }

    void viv() {
        for (int i = 0; i < 7; i++) {
            System.out.println("");
            for (int j = 0; j < 7; j++) System.out.print(tb1[i][j] + " ");
        }
        System.out.println("");
        for (int i = 0; i < 7; i++) {
            System.out.println("");
            for (int j = 0; j < 7; j++) System.out.print(tb2[i][j] + " ");
        }
        System.out.println("");
    }

    void zap() throws SQLException {
        String cols = "(tt1 INT, tt2 INT, tt3 INT, tt4 INT, tt5 INT, tt6 INT, tt7 INT)";
        String ins = "(tt1,tt2,tt3,tt4,tt5,tt6,tt7) VALUES (?,?,?,?,?,?,?)";
        for (int m = 0; m < 2; m++) {
            String tname = m == 0 ? tablename : tablename2;
            int[][] mx = m == 0 ? tb1 : tb2;
            stat.executeUpdate("CREATE TABLE IF NOT EXISTS " + tname + " " + cols);
            System.out.println("Таблица '" + tname + "' создана");
            stat.executeUpdate("DELETE FROM " + tname);
            PreparedStatement ps = conn.prepareStatement("INSERT INTO " + tname + " " + ins);
            for (int i = 0; i < 7; i++) {
                for (int j = 0; j < 7; j++) ps.setInt(j + 1, mx[i][j]);
                ps.executeUpdate();
            }
            System.out.println("Таблица " + (m + 1) + " заполнена 7 строками данных!");
            ps.close();
        }
    }

    void otkr() throws SQLException {
        if (stat == null) throw new SQLException("Statement не инициализирован");
        for (int m = 0; m < 2; m++) {
            String tname = m == 0 ? tablename : tablename2;
            int[][] mx = m == 0 ? tb1 : tb2;
            ResultSet rs = stat.executeQuery("SELECT tt1,tt2,tt3,tt4,tt5,tt6,tt7 FROM " + tname);
            int row = 0;
            while (rs.next() && row < 7) {
                for (int j = 0; j < 7; j++) mx[row][j] = rs.getInt("tt" + (j + 1));
                row++;
            }
            System.out.println("Из таблицы " + (m + 1) + " загружено " + row + " строк");
            rs.close();
        }
    }

    void peremn() {
        int[][] result = new int[7][7];
        for (int i = 0; i < 7; i++)
            for (int j = 0; j < 7; j++)
                for (int k = 0; k < 7; k++)
                    result[i][j] += tb1[i][k] * tb2[k][j];
        System.out.println("Результат перемножения:");
        for (int i = 0; i < 7; i++) {
            System.out.println("");
            for (int j = 0; j < 7; j++) System.out.print(result[i][j] + " ");
        }
        System.out.println("");
        for (int i = 0; i < 7; i++)
            for (int j = 0; j < 7; j++) tb1[i][j] = result[i][j];
    }

    void tabli() throws SQLException {
        if (stat == null) throw new SQLException("Statement не инициализирован");
        ResultSet rs = stat.executeQuery("SELECT table_name FROM information_schema.tables " +
                "WHERE table_schema = 'public' AND table_type = 'BASE TABLE' ORDER BY table_name");
        System.out.println("\n=== Список всех таблиц в базе данных ===");
        int count = 0;
        while (rs.next()) { count++; System.out.println(count + ". " + rs.getString("table_name")); }
        if (count == 0) System.out.println("Таблиц в базе данных не найдено");
        else System.out.println("Всего таблиц: " + count);
        rs.close();
    }

    void exel() throws SQLException {
        if (stat == null) throw new SQLException("Statement не инициализирован");
        String filePath = System.getProperty("user.home") + "/Desktop/matrices_" + tablename + "_and_" + tablename2 + ".csv";
        try (java.io.FileWriter writer = new java.io.FileWriter(filePath, false)) {
            for (int m = 0; m < 2; m++) {
                String tname = m == 0 ? tablename : tablename2;
                ResultSet rs = stat.executeQuery("SELECT tt1,tt2,tt3,tt4,tt5,tt6,tt7 FROM " + tname);
                int row = 1;
                while (rs.next()) {
                    writer.write("strok " + row + ";");
                    for (int j = 1; j <= 7; j++) writer.write(rs.getInt("tt" + j) + ";");
                    writer.write("\n"); row++;
                }
                writer.write("\n\n"); rs.close();
            }
            System.out.println("\nОбе таблицы успешно экспортированы в Excel!");
            System.out.println("Файл сохранен: " + filePath);
            System.out.println("Откройте файл в Excel (разделитель - точка с запятой)");
        } catch (java.io.IOException e) {
            System.out.println("Ошибка при создании файла: " + e.getMessage());
        }
    }
}