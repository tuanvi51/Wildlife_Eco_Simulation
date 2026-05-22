package simulation;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class SaveLoadManager {
    // 1. Khởi tạo công cụ Gson (bật tính năng in đẹp - pretty printing)
    private Gson gson;

    public SaveLoadManager() {
        this.gson = new GsonBuilder().setPrettyPrinting().create();
    }

    // 2. Hàm Lưu game (Save)
    public void saveConfig(PopulationConfig config, String filePath) {
        // Mở file ra để ghi dữ liệu vào
        try (FileWriter writer = new FileWriter(filePath)) {
            
            // Gson tự động dịch object config thành chuỗi JSON và ghi vào file
            gson.toJson(config, writer);
            System.out.println("Đã lưu cấu hình thành công vào file: " + filePath);
            
        } catch (IOException e) {
            System.out.println("Lỗi khi lưu file: " + e.getMessage());
        }
    }

    // 3. Hàm Tải game (Load)
    public PopulationConfig loadConfig(String filePath) {
        // Mở file lên để đọc dữ liệu
        try (FileReader reader = new FileReader(filePath)) {
            
            // Gson đọc chuỗi JSON từ file và đúc lại thành object PopulationConfig
            PopulationConfig loadedConfig = gson.fromJson(reader, PopulationConfig.class);
            System.out.println("Đã tải cấu hình thành công từ file: " + filePath);
            return loadedConfig;
            
        } catch (IOException e) {
            System.out.println("Không tìm thấy file save, hệ thống sẽ dùng cấu hình mặc định!");
            // Nếu không có file save cũ, tự động tạo một bản cấu hình mới tinh
            return new PopulationConfig(); 
        }
    }
}