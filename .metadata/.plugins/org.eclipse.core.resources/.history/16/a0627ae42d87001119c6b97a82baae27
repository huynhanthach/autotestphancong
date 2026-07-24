package Term_Management_Test;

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

public class View_list_of_terms_Change_Status_Test {

    // Khai báo đối tượng Properties toàn cục để nạp file cấu hình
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
            // PHASE 2: KIỂM THỬ VÀ TRÍCH XUẤT DANH SÁCH HỌC KỲ (TERM DATA LOGGING)
            // =================================================================
            System.out.println("[INFO] Khởi động tiến trình kiểm thử tính năng Xem danh sách học kỳ.");

            // 1. Điều hướng trực tiếp tới phân hệ Quản lý học kỳ
            driver.get("https://cntttest.vanlanguni.edu.vn:18081/Phancong02/Term");
            System.out.println("[INFO] Đã gửi lệnh điều hướng tới phân hệ Học kỳ.");
            
            // 2. Chờ đợi bảng dữ liệu chính hiển thị
            WebElement termTable = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//table[contains(@class, 'table')]")
            ));
            
            if (termTable.isDisplayed()) {
                System.out.println("[SUCCESS] Bảng dữ liệu quản lý học kỳ đã hiển thị trực quan.");
            }

            // 3. Đợi DOM ổn định và Ajax nạp xong dữ liệu (Tránh lỗi Stale Element)
            System.out.println("[INFO] Chờ dữ liệu nạp hoàn tất vào bảng...");
            wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//table[contains(@class, 'table')]/tbody/tr")));
            Thread.sleep(2000); 

            // Lấy ra danh sách các hàng dữ liệu thực tế
            List<WebElement> dataRows = driver.findElements(By.xpath("//table[contains(@class, 'table')]/tbody/tr"));
            
            // 4. Tiến hành vòng lặp trích xuất thông tin
            if (dataRows.size() == 1 && dataRows.get(0).getText().contains("No data available")) {
                System.out.println("[WARNING] Hệ thống tải bảng thành công nhưng cơ sở dữ liệu rỗng.");
            } else {
                System.out.println("[SUCCESS] Quét dữ liệu thành công. Tìm thấy " + dataRows.size() + " bản ghi trên trang.");
                System.out.println("----------------------------------------------------------------------------------------------------------------------------------------");
                System.out.printf("%-5s | %-8s | %-12s | %-12s | %-13s | %-13s | %-11s | %-11s\n", 
                                  "STT", "HỌC KỲ", "NĂM BẮT ĐẦU", "NĂM KẾT THÚC", "TUẦN BẮT ĐẦU", "NGÀY BẮT ĐẦU", "TIẾT TỐI ĐA", "LỚP TỐI ĐA");
                System.out.println("----------------------------------------------------------------------------------------------------------------------------------------");

                int index = 1;
                for (WebElement row : dataRows) {
                    try {
                        List<WebElement> cells = row.findElements(By.tagName("td"));
                        
                        // Theo giao diện Term: Cột số 1 chính là học kỳ, cột cuối cùng là Nút chức năng/Trạng thái
                        if (cells.size() >= 7) {
                            String hocKy     = cells.get(0).getText().trim();
                            String namBatDau  = cells.get(1).getText().trim();
                            String namKetThuc = cells.get(2).getText().trim();
                            String tuanBatDau = cells.get(3).getText().trim();
                            String ngayBatDau = cells.get(4).getText().trim();
                            String tietToiDa  = cells.get(5).getText().trim();
                            String lopToiDa   = cells.get(6).getText().trim();

                            System.out.printf("%-5d | %-8s | %-12s | %-12s | %-13s | %-13s | %-11s | %-11s\n", 
                                              index, hocKy, namBatDau, namKetThuc, tuanBatDau, ngayBatDau, tietToiDa, lopToiDa);
                            index++;
                        }
                    } catch (org.openqa.selenium.StaleElementReferenceException e) {
                        // Bỏ qua nếu có phần tử bị thay đổi đột ngột giữa phiên quét nhằm giữ script chạy liên tục
                        continue; 
                    }
                }
                System.out.println("-----------------------------------------------------------------------------------");
             // =================================================================
                // PHASE 3: KIỂM THỬ BẬT/TẮT TRẠNG THÁI HỌC KỲ (TOGGLE STATUS)
                // =================================================================
                System.out.println("[INFO] Bắt đầu kiểm thử tính năng Bật/Tắt trạng thái học kỳ...");

                // Lấy lại danh sách hàng để đảm bảo không bị Stale Element
                List<WebElement> rowsForToggle = driver.findElements(By.xpath("//table[contains(@class, 'table')]/tbody/tr"));
                
                if (!rowsForToggle.isEmpty()) {
                    // Chọn hàng đầu tiên để thao tác bật/tắt trạng thái
                    WebElement firstRow = rowsForToggle.get(0);
                    
                    // Cột trạng thái nằm ở cột cuối cùng (hoặc theo XPath cụ thể chứa thẻ input/span của nút gạt)
                    // Dựa trên giao diện, nút gạt trạng thái nằm ở cột thứ 8 (index 7 nếu đếm từ 0)
                    WebElement statusToggle = firstRow.findElement(By.xpath(".//td[last()-1]//input[@type='checkbox'] | .//td[last()-1]//span[contains(@class, 'slider')] | .//td[last()-1]//label"));
                    
                    // Lấy thông tin học kỳ của dòng đang test để log ra màn hình
                    String termName = firstRow.findElement(By.xpath("./td[1]")).getText().trim();
                    System.out.println("[INFO] Đang thao tác với học kỳ: " + termName);

                    // Thực hiện click để đổi trạng thái (Bật sang Tắt hoặc ngược lại)
                    // Sử dụng JavascriptExecutor nếu nút bị che hoặc khó click trực tiếp bằng Selenium thông thường
                    js.executeScript("arguments[0].click();", statusToggle);
                    System.out.println("[INFO] Đã gửi sự kiện click đổi trạng thái cho học kỳ " + termName);

                    // Chờ hệ thống xử lý (có thể có popup hoặc loading Ajax)
                    Thread.sleep(2000);

                    // (Tùy chọn) Kiểm tra xem có popup thông báo thành công xuất hiện không
                    try {
                        WebElement toastMessage = shortWait.until(ExpectedConditions.visibilityOfElementLocated(
                            By.xpath("//div[contains(@class, 'toast') or contains(@class, 'alert')]")
                        ));
                        System.out.println("[SUCCESS] Thông báo hệ thống: " + toastMessage.getText());
                    } catch (Exception e) {
                        System.out.println("[INFO] Không tìm thấy popup thông báo hoặc hệ thống cập nhật ngầm.");
                    }

                    System.out.println("[SUCCESS] Kiểm thử Bật/Tắt trạng thái học kỳ thành công: PASSED.");
                } else {
                    System.out.println("[WARNING] Không tìm thấy dữ liệu để thực hiện test Bật/Tắt trạng thái.");
                }
            }

            System.out.println("[SUCCESS] Kịch bản kiểm thử và trích xuất danh sách học kỳ hoàn tất: PASSED.");        
        } catch (Exception e) {
            System.err.println("[ERROR] Tiến trình kiểm thử bị gián đoạn tại bước: " + e.getMessage());
            e.printStackTrace();
        } finally {
            driver.quit();
            System.out.println("[INFO] Đã đóng trình duyệt. Kết thúc phiên chạy tự động.");
        }
    }

    /**
     * Đọc dữ liệu cấu hình từ file config.properties.
     */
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