package Statistics_Management_Test;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import Login_Logout_test.LoginByProChrome;

import java.time.Duration;
import java.util.List;

/**
 * Kịch bản Kiểm thử Tự động: Thống kê lịch giảng dạy (Tích hợp bộ lọc).
 
 */
public class Schedule_Statistics_Test {

    public static void main(String[] args) {
        
        // =================================================================
        // BƯỚC 1: KHỞI TẠO MÔI TRƯỜNG & THIẾT LẬP CHROME PROFILE
        // =================================================================
        ChromeOptions options = new ChromeOptions();
        options.setAcceptInsecureCerts(true); 
        options.addArguments("--remote-allow-origins=*");
        
        // Cấu hình thư mục chứa profile độc lập của trình duyệt để lưu session/cookie
        String userProfilePath = "C:\\Chrome\\ChromeAutomation";
        options.addArguments("--user-data-dir=" + userProfilePath);

        WebDriver driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        JavascriptExecutor js = (JavascriptExecutor) driver;
        Actions actions = new Actions(driver);

        try {
        	// =================================================================
            // GIAI ĐOẠN 1: TRUY CẬP TRANG LOGIN & XỬ LÝ XÁC THỰC TÀI KHOẢN
            // =================================================================
        	LoginByProChrome loginPage = new LoginByProChrome(driver);
            loginPage.executeLogin();


            // =================================================================
            // GIAI ĐOẠN 2: THIẾT LẬP BỘ LỌC ĐẦU VÀO
            // =================================================================
            // Điều hướng sang phân hệ Thống kê lịch giảng dạy
            System.out.println("[INFO] Điều hướng tới phân hệ Thống kê lịch giảng dạy...");
            driver.get("https://cntttest.vanlanguni.edu.vn:18081/Phancong02/Statistics/Timetable"); 
            Thread.sleep(3000);

            // 2.1 Chọn học kỳ 777
            WebElement termContainer = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//span[contains(@id,'select2-term-container')]/ancestor::span[contains(@class,'select2')]")
            ));
            termContainer.click();
            Thread.sleep(1000);

            WebElement termSearchField = wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("select2-search__field")));
            termSearchField.sendKeys("777");
            Thread.sleep(1000);
            
            // Click chọn trực tiếp item thay vì nhấn Enter để tránh reload trang
            wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//ul[contains(@id,'results')]//li[text()='777' or contains(.,'777')]"))).click();
            System.out.println("[SUCCESS] Đã chọn Học kỳ: 777.");
            
            System.out.println("[WAIT] Tạm dừng 5 giây chờ hệ thống đồng bộ ma trận lịch giảng dạy...");
            Thread.sleep(5000);

            // 2.2 Định vị ô nhập liệu "Lọc giảng viên"
            WebElement lecturerInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//input[@placeholder='Lọc giảng viên' or contains(@id,'lecturer')]")
            ));
            lecturerInput.clear();
            lecturerInput.sendKeys("Jesus");
            Thread.sleep(1000);
            lecturerInput.sendKeys(Keys.ENTER); 
            System.out.println("[SUCCESS] Đã nhập giảng viên 'Jesus' và lọc.");
            Thread.sleep(3500); 

            // 2.3 Thực hiện trích xuất dữ liệu lần 1
            System.out.println("\n============= [KẾT QUẢ TRÍCH XUẤT 1: GIẢNG VIÊN JESUS] =============");
            printScheduleData(driver);
            System.out.println("==================================================================\n");

            
        } catch (Exception e) {
            System.err.println("[CRITICAL ERROR] Tiến trình kiểm thử bị gián đoạn: " + e.getMessage());
            e.printStackTrace();
        } finally {
            driver.quit();
            System.out.println("[INFO] Đã giải phóng tài nguyên WebDriver.");
        }
    }

    private static void printScheduleData(WebDriver driver) {
        List<WebElement> cells = driver.findElements(By.xpath("//table[contains(@class,'table')]//tbody//td[not(input) and string-length(text()) > 2] | //div[contains(@class,'schedule-card') or contains(@class,'event')]"));
        
        if (cells.isEmpty()) {
            System.out.println("[INFO] Ma trận lịch trống hoặc không tìm thấy dữ liệu thỏa mãn.");
        } else {
            int count = 1;
            for (WebElement cell : cells) {
                String cellText = cell.getText().trim();
                if (!cellText.isEmpty()) {
                    System.out.println("Lịch ghi nhận #" + count + ": " + cellText.replace("\n", " | "));
                    count++;
                    if (count > 10) { 
                        System.out.println("[...] Hệ thống còn các lịch biểu khác bên dưới bảng.");
                        break;
                    }
                }
            }
        }
    }
}