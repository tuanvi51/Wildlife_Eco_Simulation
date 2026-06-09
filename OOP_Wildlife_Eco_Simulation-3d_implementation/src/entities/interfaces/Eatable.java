package entities.interfaces;

public interface Eatable {
    /**
     * Kiểm tra xem nguồn thức ăn này còn ăn được không
     */
    boolean hasResource();

    /**
     * Tiêu thụ một lượng thức ăn
     * @param amount Lượng muốn ăn
     * @return Lượng thức ăn thực tế ăn được
     */
    double consume(double amount);
}
