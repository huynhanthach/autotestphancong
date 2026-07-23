package Major_Management_Test;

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

import java.time.Duration;
import java.util.List;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class View_list_of_majors_Test {

    private static final Properties prop = new Properties();

   
    	    public static void main(String[] args) {
    	        
    	        // =================================================================
    	        // BƯỚC 1: KHỞI TẠO MÔI TRƯỜNG & THIẾT LẬP CHROME PROFILE
    	        // =================================================================
    	        loadConfig();
    	        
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
            // PHASE 2: KIỂM THỬ VÀ TRÍCH XUẤT DANH SÁCH NGÀNH (MAJOR DATA LOGGING)
            // =================================================================
            System.out.println("[INFO] Khởi động tiến trình kiểm thử tính năng Xem danh sách Ngành.");

            // 1. Điều hướng trực tiếp tới phân hệ Quản lý ngành
            driver.get("https://cntttest.vanlanguni.edu.vn:18081/Phancong02/Major");
            System.out.println("[INFO] Đã gửi lệnh điều hướng tới phân hệ Ngành.");
            
            // 2. Chờ bảng dữ liệu ngành hiển thị trực quan
            WebElement majorTable = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//table[contains(@class, 'table')]")
            ));
            
            if (majorTable.isDisplayed()) {
                System.out.println("[SUCCESS] Bảng dữ liệu quản lý ngành đã hiển thị.");
            }

            // 3. Đợi dữ liệu Ajax nạp xong hoàn toàn vào cấu trúc tbody
            System.out.println("[INFO] Chờ nạp bản ghi vào bảng...");
            wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//table[contains(@class, 'table')]/tbody/tr")));
            Thread.sleep(2000); 

            // Lấy ra danh sách toàn bộ các dòng (Rows) hiện tại của bảng ngành
            List<WebElement> dataRows = driver.findElements(By.xpath("//table[contains(@class, 'table')]/tbody/tr"));
            
            // 4. Quét sâu vào nội dung chi tiết bên trong từng dòng và in ra Console Log
            if (dataRows.size() == 1 && dataRows.get(0).getText().contains("No data available")) {
                System.out.println("[WARNING] Hệ thống tải bảng thành công nhưng cơ sở dữ liệu rỗng.");
            } else {
                System.out.println("[SUCCESS] Quét dữ liệu thành công. Tìm thấy " + dataRows.size() + " bản ghi trên trang.");
                System.out.println("----------------------------------------------------------------------------------------------------------------------------------------");
                System.out.printf("%-5s | %-18s | %-35s | %-15s | %-15s\n", 
                                  "STT", "MÃ NGÀNH", "TÊN NGÀNH", "TÊN VIẾT TẮT", "CTĐT");
                System.out.println("----------------------------------------------------------------------------------------------------------------------------------------");

                int index = 1;
                for (WebElement row : dataRows) {
                    try {
                        List<WebElement> cells = row.findElements(By.tagName("td"));
                        
                        // Đảm bảo dòng có tối thiểu 5 ô dữ liệu (gồm cả STT và các cột thông tin) trước khi đọc dữ liệu
                        if (cells.size() >= 5) {
                            String maNganh    = cells.get(1).getText().trim();
                            String tenNganh   = cells.get(2).getText().trim();
                            String vietTat    = cells.get(3).getText().trim();
                            String ctdt       = cells.get(4).getText().trim();

                            System.out.printf("%-5d | %-18s | %-35s | %-15s | %-15s\n", 
                                              index, maNganh, tenNganh, vietTat, ctdt);
                            index++;
                        }
                    } catch (org.openqa.selenium.StaleElementReferenceException e) {
                        // Bỏ qua lỗi DOM nếu dòng dữ liệu bị render lại đột ngột
                        continue; 
                    }
                }
                System.out.println("----------------------------------------------------------------------------------------------------------------------------------------");
            }

            System.out.println("[SUCCESS] Kịch bản kiểm thử và trích xuất danh sách ngành hoàn tất: PASSED.");        
        } catch (Exception e) {
            System.err.println("[ERROR] Tiến trình kiểm thử bị gián đoạn tại bước: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // Giải phóng tài nguyên trình duyệt WebDriver sạch sẽ
            driver.quit();
            System.out.println("[INFO] Đã đóng trình duyệt. Kết thúc phiên chạy tự động.");
        }
    }

    
    private static void loadConfig() {
        try {
            FileInputStream fis = new FileInputStream("config.properties");
            prop.load(fis);
            fis.close();
            System.out.println("[INFO] Đã đọc file config.properties tại thư mục gốc.");
        } catch (IOException e) {
            try {
                FileInputStream fis = new FileInputStream("src/config.properties");
                prop.load(fis);
                fis.close();
                System.out.println("[INFO] Đã đọc file config.properties tại thư mục src.");
            } catch (IOException ex) {
                System.err.println("[ERROR] Không tìm thấy file config.properties.");
            }
        }
    }
}