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
 * Kịch bản Kiểm thử Tự động: Đăng nhập -> Thống kê số giờ giảng viên -> Đồng bộ bộ lọc -> Duyệt qua 3 Tab và in dữ liệu.
 */
public class Lecturer_Hours_Statistics_Test {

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
            // Điều hướng thẳng tới phân hệ Số giờ quy đổi giảng viên
            System.out.println("[INFO] Điều hướng tới phân hệ Số giờ quy đổi...");
            driver.get("https://cntttest.vanlanguni.edu.vn:18081/Phancong02/Statistics/Remuneration"); 

            // =================================================================
            // GIAI ĐOẠN 2: ĐIỀU HƯỚNG URL & THIẾT LẬP BỘ LỌC ĐẦU VÀO
            // =================================================================
            System.out.println("[INFO] Điều hướng tới phân hệ Thống kê số giờ giảng viên...");
            driver.get("https://cntttest.vanlanguni.edu.vn:18081/Phancong02/Statistics"); 
            
            // 2.1 Thiết lập bộ lọc "Học kỳ" (Mục tiêu: 777)
            WebElement termDropdown = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//span[@id='select2-term-container']/ancestor::span[contains(@class,'select2')]")
            ));
            termDropdown.click();
            Thread.sleep(1000);
            wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//ul[@id='select2-term-results']//li[text()='777' or contains(.,'777')]")
            )).click();
            System.out.println("[SUCCESS] Đã đồng bộ cấu hình Học kỳ: 777");
            Thread.sleep(2500); // Chờ biểu đồ render tải lại dữ liệu mới

            // =================================================================
            // GIAI ĐOẠN 3: TƯƠNG TÁC VÀ TRÍCH XUẤT DỮ LIỆU QUA 3 LAYER TAB
            // =================================================================
            
            // -----------------------------------------------------------------
            // TAB 1: BIỂU ĐỒ (Mặc định) -> In thông tin tổng quan và danh sách
            // -----------------------------------------------------------------
            System.out.println("\n==================== TAB 1: BIỂU ĐỒ ====================");
            try {
                WebElement chartTitle = driver.findElement(By.xpath("//h2[contains(text(),'Thống kê')] | //div[contains(@class,'card-header')]//h3"));
                WebElement chartSummary = driver.findElement(By.xpath("//h3[contains(text(),'Số giảng viên')] | //div[contains(text(),'Số giảng viên')] | //*[contains(text(),'Tổng số giờ')]"));
                System.out.println("Tiêu đề: " + chartTitle.getText().trim());
                System.out.println("Tổng quan: " + chartSummary.getText().trim());
            } catch (Exception e) {
                System.out.println("[WARNING] Không tìm thấy phần tử text tổng quan của Biểu đồ.");
            }
            
            // Đọc tên giảng viên hiển thị bên cạnh các cột biểu đồ (ApexCharts / Chart.js thường render text trong thẻ svg hoặc div)
            List<WebElement> chartLabels = driver.findElements(By.xpath("//div[contains(@class,'chart')]//text | //*[contains(@class,'apexcharts-canvas')]//*[local-name()='tspan']"));
            if (!chartLabels.isEmpty()) {
                System.out.println("Danh sách thông tin ghi nhận từ biểu đồ:");
                for (int i = 0; i < Math.min(chartLabels.size(), 10); i++) { // Giới hạn in 10 dòng đầu để tránh loãng log
                    System.out.println("- " + chartLabels.get(i).getText().trim());
                }
            } else {
                System.out.println("[INFO] Không trích xuất được text trực tiếp từ Canvas đồ họa.");
            }
            Thread.sleep(1500);

            // -----------------------------------------------------------------
            // TAB 2: BẢNG BIỂU -> Kích hoạt Tab và đọc dữ liệu Table
            // -----------------------------------------------------------------
            System.out.println("\n==================== TAB 2: BẢNG BIỂU ====================");
            WebElement tableTabBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//a[contains(.,'Bảng biểu')] | //li[contains(.,'Bảng biểu')]")
            ));
            tableTabBtn.click();
            System.out.println("[INFO] Đã chuyển sang chế độ hiển thị Bảng biểu.");
            Thread.sleep(2000); // Chờ bảng dữ liệu kết xuất cấu trúc DOM

            // Đọc dữ liệu từ thẻ <table>
            List<WebElement> tableRows = driver.findElements(By.xpath("//table[contains(@id,'table') or contains(@class,'table')]//tbody//tr"));
            if (tableRows.isEmpty()) {
                System.out.println("[INFO] Bảng biểu hiện tại không chứa dữ liệu.");
            } else {
                System.out.println("Dữ liệu cấu trúc dòng (In tối đa 5 hàng đầu):");
                for (int i = 0; i < Math.min(tableRows.size(), 5); i++) {
                    System.out.println("Hàng " + (i + 1) + ": " + tableRows.get(i).getText().replace("\n", " | ").trim());
                }
            }

            // -----------------------------------------------------------------
            // TAB 3: CHI TIẾT -> Kích hoạt Tab và trích xuất thông tin
            // -----------------------------------------------------------------
            System.out.println("\n==================== TAB 3: CHI TIẾT ====================");
            WebElement detailTabBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//a[contains(.,'Chi tiết')] | //li[contains(.,'Chi tiết')]")
            ));
            detailTabBtn.click();
            System.out.println("[INFO] Đã chuyển sang chế độ hiển thị Chi tiết.");
            Thread.sleep(2000); // Chờ danh sách chi tiết tải dữ liệu

            // Trích xuất dữ liệu chi tiết (Bảng hoặc Danh sách thẻ div nội dung)
            List<WebElement> detailRecords = driver.findElements(By.xpath("//table//tbody//tr | //div[contains(@class,'detail-item')]"));
            if (detailRecords.isEmpty()) {
                System.out.println("[INFO] Không tìm thấy bản ghi chi tiết nào.");
            } else {
                System.out.println("Dữ liệu chi tiết thu thập được (In tối đa 5 hàng đầu):");
                for (int i = 0; i < Math.min(detailRecords.size(), 5); i++) {
                    System.out.println("Bản ghi " + (i + 1) + ": " + detailRecords.get(i).getText().replace("\n", " | ").trim());
                }
            }
            System.out.println("========================================================\n");

            // Giữ màn hình ổn định 2 giây trước khi kết thúc kịch bản
            Thread.sleep(2000);
            System.out.println("[SUCCESS] Kịch bản kiểm thữ Thống kê hoàn thành không có lỗi.");

        } catch (Exception e) {
            System.err.println("[CRITICAL ERROR] Kịch bản kiểm thử bị hủy do ngoại lệ: " + e.getMessage());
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
                System.err.println("[FATAL] Lỗi cấu hình: Không tìm thấy tập tin 'config.properties'.");
            }
        }
    }
}
