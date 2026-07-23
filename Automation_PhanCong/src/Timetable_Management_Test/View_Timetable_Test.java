package Timetable_Management_Test;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.FileInputStream;
import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.Properties;

/**
 * Kịch bản Kiểm thử Tự động: Đăng nhập -> Xem Thời khóa biểu cá nhân -> Tra cứu theo bộ lọc cô lập -> Trích xuất dữ liệu.
 */
public class View_Timetable_Test {

    private static final Properties prop = new Properties();

    public static void main(String[] args) {
        
        // =================================================================
        // BƯỚC 1: KHỞI TẠO & CẤU HÌNH MÔI TRƯỜNG
        // =================================================================
        loadConfig();
        String username = prop.getProperty("VLU_USERNAME").trim(); 
        String password = prop.getProperty("VLU_PASSWORD").trim();  

        ChromeOptions options = new ChromeOptions();
        options.setAcceptInsecureCerts(true); 
        options.addArguments("--remote-allow-origins=*");

        WebDriver driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(3));

        try {
            // =================================================================
            // GIAI ĐOẠN 1: XÁC THỰC TÀI KHOẢN (ĐĂNG NHẬP)
            // =================================================================
            System.out.println("[INFO] Bắt đầu luồng xác thực tài khoản...");
            driver.get("https://cntttest.vanlanguni.edu.vn:18081/Phancong02/Account/Login");

            WebElement vluLoginButton = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//a[contains(@href, 'Challenge')] | //button[contains(., 'Văn Lang')] | //a[contains(., 'Đăng nhập')] | //button[@type='submit']")
            ));
            vluLoginButton.click();

            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("i0116"))).sendKeys(username);
            wait.until(ExpectedConditions.elementToBeClickable(By.id("idSIButton9"))).click();
            Thread.sleep(2000); 

            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("i0118"))).sendKeys(password);
            wait.until(ExpectedConditions.elementToBeClickable(By.id("idSIButton9"))).click();

            System.out.println("[WAIT] Đang chờ phản hồi xác thực đa yếu tố (MFA)...");
            Thread.sleep(20000); 

            try { shortWait.until(ExpectedConditions.elementToBeClickable(By.id("idSIButton9"))).click(); } catch (Exception e) {}
            try {
                shortWait.until(ExpectedConditions.elementToBeClickable(By.xpath("//a[contains(text(),'Đăng nhập')] | //button[contains(text(),'Đăng nhập')] | //a[contains(@href,'Login')]"))).click();
            } catch (Exception e) {}

            wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//span[contains(text(),'thach.')] | //*[contains(@class,'user-name')] | //a[contains(@class,'nav-link')]//span")));
            System.out.println("[SUCCESS] Thiết lập phiên làm việc thành công.");
            Thread.sleep(2000); 

            // =================================================================
            // GIAI ĐOẠN 2: ĐIỀU HƯỚNG & KÍCH HOẠT BỘ LỌC THEO YÊU CẦU CÔ LẬP
            // =================================================================
            System.out.println("[INFO] Điều hướng tới phân hệ Xem Thời khóa biểu...");
            driver.get("https://cntttest.vanlanguni.edu.vn:18081/Phancong02/Timetable");
            
            // -----------------------------------------------------------------
            // 2.1 Cấu hình bộ lọc 1 "Học kỳ" (Mục tiêu: 777)
            // -----------------------------------------------------------------
            WebElement termDropdown = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//span[@id='select2-term-container']/ancestor::span[contains(@class,'select2')]")
            ));
            termDropdown.click();
            Thread.sleep(1000);
            
            // Click chọn trực tiếp dòng chứa giá trị '777'
            WebElement optionTerm = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//ul[@id='select2-term-results']//li[text()='777' or contains(.,'777')]")
            ));
            optionTerm.click();
            System.out.println("[SUCCESS] Ô 1: Đã chọn Học kỳ: 777");
            
            // Chờ hệ thống nạp lại và đồng bộ DOM của các ô select2 phía sau
            Thread.sleep(2500);

            // -----------------------------------------------------------------
            // 2.2 Cấu hình bộ lọc 2 "Tuần" -> Bấm vào rồi bỏ qua, không nhập gì
            // -----------------------------------------------------------------
            WebElement weekDropdown = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//span[@id='select2-week-container']/ancestor::span[contains(@class,'select2')]")
            ));
            weekDropdown.click();
            System.out.println("[INFO] Ô 2: Đã kích hoạt ô chọn Tuần.");
            Thread.sleep(1000); 
            
            // Bấm lại một lần nữa vào chính nó hoặc khoảng không để đóng dropdown lại và giữ nguyên mặc định (Tuần 7)
            weekDropdown.click();
            System.out.println("[SUCCESS] Ô 2: Đã bỏ qua bước nhập (Giữ nguyên mặc định hệ thống).");
            Thread.sleep(1500); 

            // -----------------------------------------------------------------
            // 2.3 Cấu hình bộ lọc 3 "Giảng viên" -> Bấm vào và gõ "Jesus"
            // -----------------------------------------------------------------
            WebElement lecturerDropdown = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//span[@id='select2-lecturer-container']/ancestor::span[contains(@class,'select2')]")
            ));
            lecturerDropdown.click();
            System.out.println("[INFO] Ô 3: Đã kích hoạt ô chọn Giảng viên.");
            Thread.sleep(1000);
            
            // Định vị ô nhập liệu duy nhất đang mở trên màn hình để gõ chữ "Jesus"
            WebElement lecturerSearchField = wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("select2-search__field")));
            lecturerSearchField.sendKeys("Jesus");
            Thread.sleep(1500); // Chờ bộ lọc danh sách giảng viên xử lý hoàn tất

            // Tìm và click chính xác dòng kết quả 'Jesus' từ danh sách đổ xuống
            WebElement optionLecturer = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//ul[@id='select2-lecturer-results']//li[contains(text(), 'Jesus')]")
            ));
            optionLecturer.click();
            System.out.println("[SUCCESS] Ô 3: Đã chọn thành công Giảng viên: Jesus");
            
            // Đợi 4 giây cuối để toàn bộ bảng lịch học kết xuất dữ liệu
            Thread.sleep(4000); 

            // =================================================================
            // GIAI ĐOẠN 3: ĐỌC VÀ TRÍCH XUẤT DỮ LIỆU THỜI KHÓA BIỂU
            // =================================================================
            System.out.println("\n============= THÔNG TIN THỜI KHÓA BIỂU CÁ NHÂN =============");
            
            try {
                WebElement durationTitle = driver.findElement(By.xpath("//div[contains(@class, 'alert-primary') or contains(text(), 'Từ ngày')]"));
                System.out.println("Thời gian: " + durationTitle.getText().trim());
            } catch (Exception e) {
                System.out.println("Thời gian: Tuần hiển thị hiện tại.");
            }
            System.out.println("------------------------------------------------------------");

            // Quét toàn bộ bảng lịch học dựa trên từ khóa cốt lõi "Mã LHP"
            List<WebElement> scheduleCards = driver.findElements(By.xpath("//tbody//td[contains(., 'Mã LHP')] | //div[contains(., 'Mã LHP')]"));
            
            if (scheduleCards.isEmpty()) {
                System.out.println("[INFO] Không tìm thấy dữ lịch dạy học nào hiển thị trên bảng tuần này.");
            } else {
                int count = 1;
                for (WebElement card : scheduleCards) {
                    String textData = card.getText().trim();
                    if (!textData.isEmpty()) {
                        System.out.println("Lớp học #" + count + ":");
                        System.out.println(textData);
                        System.out.println("------------------------------------------------------------");
                        count++;
                    }
                }
            }
            System.out.println("============================================================\n");

        } catch (Exception e) {
            System.err.println("[CRITICAL ERROR] Kịch bản kiểm thử gián đoạn: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // Giải phóng trình duyệt sạch sẽ
            driver.quit();
            System.out.println("[INFO] Tiến trình giải phóng tài nguyên WebDriver hoàn tất.");
        }
    }

    private static void loadConfig() {
        try {
            FileInputStream fis = new FileInputStream("config.properties");
            prop.load(fis);
            fis.close();
            System.out.println("[INFO] Nạp cấu hình hệ thống toàn cục thành công.");
        } catch (IOException e) {
            try {
                FileInputStream fis = new FileInputStream("src/config.properties");
                prop.load(fis);
                fis.close();
            } catch (IOException ex) {
                System.err.println("[FATAL] Lỗi phân giải cấu hình: Không tìm thấy gói tài nguyên 'config.properties'.");
            }
        }
    }
}