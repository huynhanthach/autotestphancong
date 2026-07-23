package Statistics_Management_Test;


import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import Login_Logout_test.LoginByProChrome;

import java.io.FileInputStream;
import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.Properties;

/**
 * Kịch bản Kiểm thử Tự động: Đăng nhập -> Thống kê số giờ giảng viên -> Thống kê theo Năm học 
 * -> Ngành: The Lampb Of God -> Loại GV: Cơ hữu -> Duyệt 3 Tab và trích xuất dữ liệu.
 */
public class Lecturer_Hours_By_Year_Filters_Test {

	private static final Properties prop = new Properties();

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
        WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(3));
        JavascriptExecutor js = (JavascriptExecutor) driver;
        
        // Khởi tạo bộ Actions toàn cục để điều hướng tọa độ chuột
        Actions actions = new Actions(driver);

        // Biến lưu trữ mã cấp bậc sẽ được kiểm thử xuyên suốt luồng (Mặc định ban đầu là 5554)
        String targetRankCode = "5554";

        try {
        	// =================================================================
            // GIAI ĐOẠN 1: TRUY CẬP TRANG LOGIN & XỬ LÝ XÁC THỰC TÀI KHOẢN
            // =================================================================
        	LoginByProChrome loginPage = new LoginByProChrome(driver);
            loginPage.executeLogin();
            // =================================================================
            // GIAI ĐOẠN 2: ĐIỀU HƯỚNG URL & THIẾT LẬP BỘ LỌC NĂM HỌC + CƠ HỮU
            // =================================================================
            System.out.println("[INFO] Điều hướng tới phân hệ Thống kê số giờ giảng viên...");
            driver.get("https://cntttest.vanlanguni.edu.vn:18081/Phancong02/Statistics"); 
            Thread.sleep(2000);

            // 2.1 Chọn "Thống kê theo" -> Chọn "Năm học"
            WebElement typeDropdown = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//span[contains(@id,'select2-type-container') or contains(@id,'select2-thongke')]/ancestor::span[contains(@class,'select2')] | //label[contains(.,'Thống kê theo')]/..//span[contains(@class,'select2')]")
            ));
            typeDropdown.click();
            Thread.sleep(1000);
            wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//ul[contains(@id,'results')]//li[text()='Năm học' or contains(.,'Năm học')]")
            )).click();
            System.out.println("[SUCCESS] Đã chọn chế độ: Thống kê theo Năm học");
            Thread.sleep(2000); // Chờ giao diện ẩn Học kỳ và hiện Năm học

            // 2.2 Cấu hình bộ lọc "Năm học" -> Chọn "2027 - 2030"
            WebElement yearDropdown = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//span[contains(@id,'select2-year-container') or contains(@id,'select2-namhoc') or contains(@id,'select2-year')]/ancestor::span[contains(@class,'select2')] | //label[contains(.,'Năm học:')]/..//span[contains(@class,'select2')]")
            ));
            yearDropdown.click();
            Thread.sleep(1000);
            wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//ul[contains(@id,'results')]//li[contains(text(),'2027 - 2030')]")
            )).click();
            System.out.println("[SUCCESS] Đã cấu hình Năm học: 2027 - 2030");
            Thread.sleep(1500);

            // 2.3 Cấu hình bộ lọc "Ngành" -> Chọn "The Lampb Of God"
            WebElement majorDropdown = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//span[contains(@id,'select2-major-container') or contains(@id,'select2-nganh')]/ancestor::span[contains(@class,'select2')] | //label[contains(.,'Ngành:')]/..//span[contains(@class,'select2')]")
            ));
            majorDropdown.click();
            Thread.sleep(1000);
            wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//ul[contains(@id,'results')]//li[text()='The Lampb Of God' or contains(.,'The Lampb Of God')]")
            )).click();
            System.out.println("[SUCCESS] Đã cấu hình Ngành: The Lampb Of God");
            Thread.sleep(1500);

            // 2.4 Cấu hình bộ lọc "Loại giảng viên" -> Chọn "Cơ hữu"
            WebElement lecturerTypeDropdown = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//span[contains(@id,'select2-lecturer-type-container') or contains(@id,'select2-loaigiangvien') or contains(@id,'select2-lecturertype')]/ancestor::span[contains(@class,'select2')] | //label[contains(.,'Loại giảng viên:')]/..//span[contains(@class,'select2')]")
            ));
            lecturerTypeDropdown.click();
            Thread.sleep(1000);
            wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//ul[contains(@id,'results')]//li[text()='Cơ hữu' or contains(.,'Cơ hữu')]")
            )).click();
            System.out.println("[SUCCESS] Đã cấu hình Loại giảng viên: Cơ hữu");
            
            // Đợi 3 giây để hệ thống đồng bộ và kết xuất dữ liệu đồ thị theo các tiêu chí mới
            Thread.sleep(3000);

            // =================================================================
            // GIAI ĐOẠN 3: DUYỆT QUA 3 LAYER TAB VÀ TRÍCH XUẤT DỮ LIỆU
            // =================================================================
            
            // -----------------------------------------------------------------
            // TAB 1: BIỂU ĐỒ (Mặc định)
            // -----------------------------------------------------------------
            System.out.println("\n==================== TAB 1: BIỂU ĐỒ ====================");
            try {
                WebElement summaryText = driver.findElement(By.xpath("//h3[contains(text(),'Số giảng viên')] | //div[contains(text(),'Số giảng viên')] | //*[contains(text(),'Tổng số giờ')]"));
                System.out.println("Thông tin tổng quan: " + summaryText.getText().trim());
            } catch (Exception e) {
                System.out.println("[WARNING] Không định vị được văn bản tóm tắt biểu đồ.");
            }

            // Thu thập danh sách tên giảng viên và số giờ từ các nhãn đồ họa
            List<WebElement> chartLabels = driver.findElements(By.xpath("//*[local-name()='svg']//*[local-name()='tspan'] | //div[contains(@class,'chart')]//text"));
            if (!chartLabels.isEmpty()) {
                System.out.println("Dữ liệu thu thập từ Biểu đồ (Top 10 dòng):");
                int printedCount = 0;
                for (WebElement label : chartLabels) {
                    String val = label.getText().trim();
                    if (!val.isEmpty() && printedCount < 10) {
                        System.out.println("- " + val);
                        printedCount++;
                    }
                }
            } else {
                System.out.println("[INFO] Không trích xuất được dữ liệu text thô từ sơ đồ đồ họa.");
            }
            Thread.sleep(1500);

            // -----------------------------------------------------------------
            // TAB 2: BẢNG BIỂU
            // -----------------------------------------------------------------
            System.out.println("\n==================== TAB 2: BẢNG BIỂU ====================");
            WebElement tableTabBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//a[contains(.,'Bảng biểu')] | //li[contains(.,'Bảng biểu')]")
            ));
            tableTabBtn.click();
            System.out.println("[INFO] Đã chuyển sang chế độ hiển thị Bảng biểu.");
            Thread.sleep(2500); 

            List<WebElement> tableRows = driver.findElements(By.xpath("//table[contains(@class,'table')]//tbody//tr"));
            if (tableRows.isEmpty()) {
                System.out.println("[INFO] Không có dữ liệu hiển thị trong cấu trúc Bảng biểu.");
            } else {
                System.out.println("Dữ liệu chi tiết thu thập từ Bảng biểu (In 5 hàng đầu):");
                for (int i = 0; i < Math.min(tableRows.size(), 5); i++) {
                    System.out.println("Hàng " + (i + 1) + ": " + tableRows.get(i).getText().replace("\n", " | ").trim());
                }
            }

            // -----------------------------------------------------------------
            // TAB 3: CHI TIẾT
            // -----------------------------------------------------------------
            System.out.println("\n==================== TAB 3: CHI TIẾT ====================");
            WebElement detailTabBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//a[contains(.,'Chi tiết')] | //li[contains(.,'Chi tiết')]")
            ));
            detailTabBtn.click();
            System.out.println("[INFO] Đã chuyển sang chế độ hiển thị Chi tiết.");
            Thread.sleep(2500); 

            List<WebElement> detailRecords = driver.findElements(By.xpath("//table//tbody//tr | //div[contains(@class,'detail-item')]"));
            if (detailRecords.isEmpty()) {
                System.out.println("[INFO] Không tìm thấy bản ghi chi tiết nào.");
            } else {
                System.out.println("Dữ liệu phân tích từ phần Chi tiết (In 5 hàng đầu):");
                for (int i = 0; i < Math.min(detailRecords.size(), 5); i++) {
                    System.out.println("Bản ghi " + (i + 1) + ": " + detailRecords.get(i).getText().replace("\n", " | ").trim());
                }
            }
            System.out.println("========================================================\n");

            Thread.sleep(2000);
            System.out.println("[SUCCESS] Kịch bản kiểm thử Thống kê theo Năm học + Cơ hữu hoàn thành.");

        } catch (Exception e) {
            System.err.println("[CRITICAL ERROR] Kịch bản kiểm thử gián đoạn do ngoại lệ: " + e.getMessage());
            e.printStackTrace();
        } finally {
            driver.quit();
            System.out.println("[INFO] Đã giải phóng tài nguyên WebDriver.");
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
                System.err.println("[FATAL] Lỗi phân giải cấu hình: Tập tin 'config.properties' không tồn tại.");
            }
        }
    }
}
