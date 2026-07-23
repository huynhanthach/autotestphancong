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
 * Kịch bản Kiểm thử Tự động: Đăng nhập -> Thống kê số giờ giảng viên -> Thống kê theo Năm học (Ngành: Tất cả) -> Duyệt 3 Tab và in dữ liệu.
 */
public class Lecturer_Hours_By_Year_Statistics_Test {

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
            // GIAI ĐOẠN 2: ĐIỀU HƯỚNG URL & THIẾT LẬP BỘ LỌC THEO NĂM HỌC
            // =================================================================
            System.out.println("[INFO] Điều hướng tới phân hệ Thống kê số giờ giảng viên...");
            driver.get("https://cntttest.vanlanguni.edu.vn:18081/Phancong02/Statistics"); 
            Thread.sleep(2000);

            // 2.1 Đổi bộ lọc "Thống kê theo" từ Học kỳ sang "Năm học"
            WebElement typeDropdown = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//span[@id='select2-type-container' or contains(@id,'select2-thongke')]//ancestor::span[contains(@class,'select2')] | //label[contains(.,'Thống kê theo')]/..//span[contains(@class,'select2')]")
            ));
            typeDropdown.click();
            Thread.sleep(1000);
            
            WebElement optionTypeYear = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//ul[contains(@id,'results')]//li[text()='Năm học' or contains(.,'Năm học')]")
            ));
            optionTypeYear.click();
            System.out.println("[SUCCESS] Đã chuyển đổi chế độ: Thống kê theo Năm học");
            Thread.sleep(2000); 

            // 2.2 Cấu hình bộ lọc "Năm học" (Mục tiêu: 2031 - 2032)
            WebElement yearDropdown = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//span[contains(@id,'select2-year-container') or contains(@id,'select2-namhoc') or contains(@id,'select2-year')]/ancestor::span[contains(@class,'select2')] | //label[contains(.,'Năm học:')]/..//span[contains(@class,'select2')]")
            ));
            yearDropdown.click();
            Thread.sleep(1000);
            
            WebElement optionYearTarget = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//ul[contains(@id,'results')]//li[contains(text(),'2031 - 2032')]")
            ));
            optionYearTarget.click();
            System.out.println("[SUCCESS] Đã cấu hình Năm học mục tiêu: 2031 - 2032");
            Thread.sleep(2000);

            // 2.3 ĐÃ CẬP NHẬT: Đổi cấu hình bộ lọc "Ngành" thành "Tất cả"
            WebElement majorDropdown = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//span[contains(@id,'select2-major-container') or contains(@id,'select2-nganh')]/ancestor::span[contains(@class,'select2')] | //label[contains(.,'Ngành:')]/..//span[contains(@class,'select2')]")
            ));
            majorDropdown.click();
            Thread.sleep(1000);
            
            // Tìm và chọn trực tiếp dòng text "Tất cả" trong danh sách đổ xuống của ô Ngành
            WebElement optionMajorAll = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//ul[contains(@id,'results')]//li[text()='Tất cả' or contains(.,'Tất cả')]")
            ));
            optionMajorAll.click();
            System.out.println("[SUCCESS] Đã cấu hình Ngành mục tiêu: Tất cả");
            
            // Đợi 3 giây để biểu đồ ma trận nạp và render dữ liệu năm học mới với tất cả các ngành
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
                System.out.println("[WARNING] Không định vị được văn bản tóm tắt tổng số giờ.");
            }

            List<WebElement> chartLabels = driver.findElements(By.xpath("//*[local-name()='svg']//*[local-name()='tspan'] | //div[contains(@class,'chart')]//text"));
            if (!chartLabels.isEmpty()) {
                System.out.println("Dữ liệu trích xuất từ cấu trúc đồ họa (Top 10):");
                int printedCount = 0;
                for (WebElement label : chartLabels) {
                    String val = label.getText().trim();
                    if (!val.isEmpty() && printedCount < 10) {
                        System.out.println("- " + val);
                        printedCount++;
                    }
                }
            } else {
                System.out.println("[INFO] Không tìm thấy dữ liệu text thô trên luồng đồ họa.");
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
                System.out.println("Dữ liệu thu thập từ Bảng biểu (In 5 hàng đầu):");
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
            System.out.println("[SUCCESS] Kịch bản kiểm thử Thống kê hoàn thành.");

        } catch (Exception e) {
            System.err.println("[CRITICAL ERROR] Tiến trình kiểm thử bị gián đoạn: " + e.getMessage());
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