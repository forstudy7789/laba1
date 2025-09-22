import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class ShoeShopApp {
    private static final String USERS_FILE = "users.dat";
    private static final String SHOES_FILE = "shoes.dat";

    static abstract class User implements Serializable {
        protected String username;
        protected String password;
        protected String role;

        public User(String username, String password, String role) {
            this.username = username;
            this.password = password;
            this.role = role;
        }

        public abstract void showMenu(Scanner scanner, List<Shoe> shoes);

        @Override
        public String toString() {
            return "Username: " + username + ", Role: " + role;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (obj == null || getClass() != obj.getClass()) return false;
            User user = (User) obj;
            return username.equals(user.username) && role.equals(user.role);
        }
    }

    static class Employee extends User {
        public Employee(String username, String password) {
            super(username, password, "Employee");
        }

        @Override
        public void showMenu(Scanner scanner, List<Shoe> shoes) {
            while (true) {
                System.out.println("\nМеню сотрудника:");
                System.out.println("1. Добавить товар");
                System.out.println("2. Просмотреть товары");
                System.out.println("3. Редактировать товар");
                System.out.println("4. Удалить товар");
                System.out.println("5. Импортировать товары из файла");
                System.out.println("6. Экспортировать товары в файл");
                System.out.println("7. Выйти");
                System.out.print("Выберите действие: ");
                int option = scanner.nextInt();
                scanner.nextLine();

                switch (option) {
                    case 1:
                        addShoe(scanner, shoes);
                        FileManager.saveShoes(shoes);
                        break;
                    case 2:
                        viewShoes(shoes);
                        break;
                    case 3:
                        editShoe(scanner, shoes);
                        FileManager.saveShoes(shoes);
                        break;
                    case 4:
                        deleteShoe(scanner, shoes);
                        FileManager.saveShoes(shoes);
                        break;
                    case 5:
                        shoes = FileManager.importShoes();
                        FileManager.saveShoes(shoes);
                        break;
                    case 6:
                        FileManager.exportShoes(shoes);
                        break;
                    case 7:
                        return;
                    default:
                        System.out.println("Неверный выбор. Попробуйте снова.");
                }
            }
        }
    }

    static class Customer extends User {
        public Customer(String username, String password) {
            super(username, password, "Customer");
        }

        @Override
        public void showMenu(Scanner scanner, List<Shoe> shoes) {
            while (true) {
                System.out.println("\nМеню покупателя:");
                System.out.println("1. Просмотреть товары");
                System.out.println("2. Фильтровать по бренду");
                System.out.println("3. Фильтровать по размеру");
                System.out.println("4. Выйти");
                System.out.print("Выберите действие: ");
                int option = scanner.nextInt();
                scanner.nextLine();

                switch (option) {
                    case 1:
                        viewShoes(shoes);
                        break;
                    case 2:
                        filterByBrand(scanner, shoes);
                        break;
                    case 3:
                        filterBySize(scanner, shoes);
                        break;
                    case 4:
                        return;
                    default:
                        System.out.println("Неверный выбор. Попробуйте снова.");
                }
            }
        }

        private void filterByBrand(Scanner scanner, List<Shoe> shoes) {
            System.out.print("Введите бренд для фильтрации: ");
            String brand = scanner.nextLine();
            shoes.stream()
                    .filter(shoe -> shoe.getBrand().equalsIgnoreCase(brand))
                    .forEach(System.out::println);
        }

        private void filterBySize(Scanner scanner, List<Shoe> shoes) {
            System.out.print("Введите размер для фильтрации: ");
            int size = scanner.nextInt();
            scanner.nextLine();
            shoes.stream()
                    .filter(shoe -> shoe.getSize() == size)
                    .forEach(System.out::println);
        }
    }

    static class Shoe implements Serializable {
        private String id;
        private String brand;
        private String model;
        private double price;
        private int size;

        public Shoe(String id, String brand, String model, double price, int size) {
            this.id = id;
            this.brand = brand;
            this.model = model;
            this.price = price;
            this.size = size;
        }

        // Геттеры и сеттеры
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getBrand() { return brand; }
        public void setBrand(String brand) { this.brand = brand; }
        public String getModel() { return model; }
        public void setModel(String model) { this.model = model; }
        public double getPrice() { return price; }
        public void setPrice(double price) { this.price = price; }
        public int getSize() { return size; }
        public void setSize(int size) { this.size = size; }

        @Override
        public String toString() {
            return "ID: " + id + ", Brand: " + brand + ", Model: " + model +
                    ", Price: $" + price + ", Size: " + size;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (obj == null || getClass() != obj.getClass()) return false;
            Shoe shoe = (Shoe) obj;
            return id.equals(shoe.id);
        }
    }

    static class UserManager {
        private static Map<String, User> users = loadUsers();

        public static boolean register(String username, String password, String role) {
            if (users.containsKey(username)) {
                System.out.println("Пользователь с таким именем уже существует.");
                return false;
            }

            User user = role.equals("Employee") ?
                    new Employee(username, password) : new Customer(username, password);
            users.put(username, user);
            saveUsers();
            System.out.println("Пользователь успешно зарегистрирован как " + role);
            return true;
        }

        public static User login(String username, String password) {
            User user = users.get(username);
            if (user != null && user.password.equals(password)) {
                System.out.println("Авторизация успешна. Добро пожаловать, " + user.role);
                return user;
            }
            System.out.println("Неверное имя пользователя или пароль.");
            return null;
        }

        @SuppressWarnings("unchecked")
        private static Map<String, User> loadUsers() {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(USERS_FILE))) {
                return (Map<String, User>) ois.readObject();
            } catch (FileNotFoundException e) {
                return new HashMap<>(); // Файл не существует, возвращаем новую карту
            } catch (IOException | ClassNotFoundException e) {
                System.out.println("Ошибка при загрузке пользователей: " + e.getMessage());
                return new HashMap<>();
            }
        }

        private static void saveUsers() {
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(USERS_FILE))) {
                oos.writeObject(users);
            } catch (IOException e) {
                System.out.println("Ошибка при сохранении пользователей: " + e.getMessage());
            }
        }
    }

    static class FileManager {
        private static final String EXPORT_FILE = "shoes_export.txt";

        public static void exportShoes(List<Shoe> shoes) {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(EXPORT_FILE))) {
                for (Shoe shoe : shoes) {
                    writer.write(shoe.getId() + "," + shoe.getBrand() + "," +
                            shoe.getModel() + "," + shoe.getPrice() + "," + shoe.getSize());
                    writer.newLine();
                }
                System.out.println("Товары успешно экспортированы в файл.");
            } catch (IOException e) {
                System.out.println("Ошибка при экспорте товаров: " + e.getMessage());
            }
        }

        public static List<Shoe> importShoes() {
            List<Shoe> shoes = new ArrayList<>();
            try (BufferedReader reader = new BufferedReader(new FileReader(EXPORT_FILE))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] data = line.split(",");
                    Shoe shoe = new Shoe(data[0], data[1], data[2],
                            Double.parseDouble(data[3]), Integer.parseInt(data[4]));
                    shoes.add(shoe);
                }
                System.out.println("Товары успешно импортированы из файла.");
            } catch (IOException e) {
                System.out.println("Ошибка при импорте товаров: " + e.getMessage());
            }
            return shoes;
        }

        @SuppressWarnings("unchecked")
        public static List<Shoe> loadShoes() {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(SHOES_FILE))) {
                return (List<Shoe>) ois.readObject();
            } catch (FileNotFoundException e) {
                return new ArrayList<>(); // Файл не существует, возвращаем новый список
            } catch (IOException | ClassNotFoundException e) {
                System.out.println("Ошибка при загрузке товаров: " + e.getMessage());
                return new ArrayList<>();
            }
        }

        public static void saveShoes(List<Shoe> shoes) {
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(SHOES_FILE))) {
                oos.writeObject(shoes);
            } catch (IOException e) {
                System.out.println("Ошибка при сохранении товаров: " + e.getMessage());
            }
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        List<Shoe> shoes = FileManager.loadShoes();

        System.out.println("Добро пожаловать! Выберите действие:");
        System.out.println("1. Войти");
        System.out.println("2. Зарегистрироваться");
        System.out.print("Ваш выбор: ");
        int choice = scanner.nextInt();
        scanner.nextLine();

        User currentUser = null;

        if (choice == 1) {
            currentUser = login(scanner);
        } else if (choice == 2) {
            currentUser = register(scanner);
        } else {
            System.out.println("Неверный выбор. Программа завершена.");
            return;
        }

        if (currentUser != null) {
            currentUser.showMenu(scanner, shoes);
        }
    }

    private static User login(Scanner scanner) {
        System.out.print("Введите имя пользователя: ");
        String username = scanner.nextLine();
        System.out.print("Введите пароль: ");
        String password = scanner.nextLine();
        return UserManager.login(username, password);
    }

    private static User register(Scanner scanner) {
        System.out.print("Введите имя пользователя: ");
        String username = scanner.nextLine();
        System.out.print("Введите пароль: ");
        String password = scanner.nextLine();
        System.out.print("Выберите роль (1 - Сотрудник, 2 - Покупатель): ");
        int roleChoice = scanner.nextInt();
        scanner.nextLine();

        String role = roleChoice == 1 ? "Employee" : "Customer";
        if (UserManager.register(username, password, role)) {
            return UserManager.login(username, password);
        }
        return null;
    }

    private static void addShoe(Scanner scanner, List<Shoe> shoes) {
        System.out.print("Введите ID: ");
        String id = scanner.nextLine();
        System.out.print("Введите бренд: ");
        String brand = scanner.nextLine();
        System.out.print("Введите модель: ");
        String model = scanner.nextLine();
        System.out.print("Введите цену: ");
        double price = scanner.nextDouble();
        System.out.print("Введите размер: ");
        int size = scanner.nextInt();
        scanner.nextLine();

        Shoe shoe = new Shoe(id, brand, model, price, size);
        shoes.add(shoe);
        System.out.println("Товар успешно добавлен.");
    }

    private static void viewShoes(List<Shoe> shoes) {
        if (shoes.isEmpty()) {
            System.out.println("Список товаров пуст.");
            return;
        }
        shoes.forEach(System.out::println);
    }

    private static void editShoe(Scanner scanner, List<Shoe> shoes) {
        System.out.print("Введите ID товара для редактирования: ");
        String id = scanner.nextLine();
        for (Shoe shoe : shoes) {
            if (shoe.getId().equals(id)) {
                System.out.print("Введите новый бренд: ");
                shoe.setBrand(scanner.nextLine());
                System.out.print("Введите новую модель: ");
                shoe.setModel(scanner.nextLine());
                System.out.print("Введите новую цену: ");
                shoe.setPrice(scanner.nextDouble());
                System.out.print("Введите новый размер: ");
                shoe.setSize(scanner.nextInt());
                scanner.nextLine();
                System.out.println("Товар успешно отредактирован.");
                return;
            }
        }
        System.out.println("Товар с таким ID не найден.");
    }

    private static void deleteShoe(Scanner scanner, List<Shoe> shoes) {
        System.out.print("Введите ID товара для удаления: ");
        String id = scanner.nextLine();
        if (shoes.removeIf(shoe -> shoe.getId().equals(id))) {
            System.out.println("Товар успешно удален.");
        } else {
            System.out.println("Товар с таким ID не найден.");
        }
    }
}