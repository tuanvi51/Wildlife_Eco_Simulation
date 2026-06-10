package simulation;

public class Clock {
    // 1. Các thuộc tính (Attributes)
    private int currentTick;
    private int ticksPerSeason;
    private Season currentSeason;

    // 2. Hàm khởi tạo (Constructor)
    public Clock(int ticksPerSeason) {
        this.ticksPerSeason = ticksPerSeason;
        this.currentTick = 0;
        this.currentSeason = Season.SPRING; // Mặc định hệ sinh thái bắt đầu từ mùa Xuân
    }

    // 3. Phương thức đếm nhịp thời gian
    public void tick() {
        currentTick++; // Tăng thời gian lên 1 nhịp
        
        // Kiểm tra xem số nhịp tích lũy đã đủ để đổi mùa chưa
        if (currentTick >= ticksPerSeason) {
            changeSeason();
            currentTick = 0; // Reset lại bộ đếm nhịp về 0 cho mùa mới
        }
    }

    // 4. Phương thức nội bộ để xử lý đổi mùa
    private void changeSeason() {
        switch (currentSeason) {
            case SPRING:
                currentSeason = Season.SUMMER;
                break;
            case SUMMER:
                currentSeason = Season.AUTUMN;
                break;
            case AUTUMN:
                currentSeason = Season.WINTER;
                break;
            case WINTER:
                currentSeason = Season.SPRING;
                break;
        }
        System.out.println("Đã chuyển sang mùa: " + currentSeason);
    }

    // 5. Hàm lấy mùa hiện tại (Getter)
    public Season getCurrentSeason() {
        return currentSeason;
    }
}