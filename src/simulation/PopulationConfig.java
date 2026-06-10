package simulation;

public class PopulationConfig {
    // 1. Cấu hình số lượng thực thể ban đầu
    private int initialWolves;
    private int initialDeer;
    private int initialGrass;

    // 2. Cấu hình các chỉ số sinh học bổ sung
    private double wolfMaxHealth;
    private double deerMaxHealth;

    // 3. Hàm khởi tạo mặc định (Default Constructor)
    public PopulationConfig() {
        // Tự động gán các thông số mặc định khi tạo mới cấu hình
        this.initialWolves = 5;
        this.initialDeer = 20;
        this.initialGrass = 50;
        this.wolfMaxHealth = 100.0;
        this.deerMaxHealth = 100.0;
    }

    // 4. Các hàm Getter và Setter để lấy và cập nhật dữ liệu
    public int getInitialWolves() {
        return initialWolves;
    }

    public void setInitialWolves(int initialWolves) {
        this.initialWolves = initialWolves;
    }

    public int getInitialDeer() {
        return initialDeer;
    }

    public void setInitialDeer(int initialDeer) {
        this.initialDeer = initialDeer;
    }

    public int getInitialGrass() {
        return initialGrass;
    }

    public void setInitialGrass(int initialGrass) {
        this.initialGrass = initialGrass;
    }

    public double getWolfMaxHealth() {
        return wolfMaxHealth;
    }

    public void setWolfMaxHealth(double wolfMaxHealth) {
        this.wolfMaxHealth = wolfMaxHealth;
    }

    public double getDeerMaxHealth() {
        return deerMaxHealth;
    }

    public void setDeerMaxHealth(double deerMaxHealth) {
        this.deerMaxHealth = deerMaxHealth;
    }
}