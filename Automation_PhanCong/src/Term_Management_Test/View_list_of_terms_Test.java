package Term_Management_Test;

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

public class View_list_of_terms_Test {

    // Khai báo đối tượng Properties toàn cục để nạp file cấu hình
    private static final Properties prop = new Properties();

    public static void main(String[] args) {
        
        // 1. Nạp file config.properties của hệ thống
        loadConfig();

        // 2. Đọc dữ liệu tài khoản và mật khẩu từ file config (Xóa khoảng trắng bằng .trim())
        String username = prop.getProperty("VLU_USERNAME").trim(); 
        String password = prop.getProperty("VLU_PASSWORD").trim();  
        
        // Khởi tạo cấu hình trình duyệt Chrome
        ChromeOptions options = new ChromeOptions();
        options.setAcceptInsecureCerts(true); 
        options.addArguments("--remote-allow-origins=*");

        WebDriver driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        
        // Tăng thời gian chờ đợi tường minh (Explicit Wait) để tránh lỗi bất đồng bộ mạng
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(3));

        try {
            // =================================================================
            // PHASE 1: KIỂM THỬ TÍNH NĂNG ĐĂNG NHẬP (LOGIN VERIFICATION)
            // =================================================================
            System.out.println("[INFO] Khởi động tiến trình kiểm thử tính năng Đăng nhập.");
            driver.get("https://cntttest.vanlanguni.edu.vn:18081/Phancong02/Account/Login");

            // 1. Tương tác với cổng điều hướng đăng nhập tài khoản Văn Lang
            WebElement vluLoginButton = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//a[contains(@href, 'Challenge')] | //button[contains(., 'Văn Lang')] | //a[contains(., 'Đăng nhập')] | //button[@type='submit']")
            ));
            vluLoginButton.click();

            // 2. Nhập thông tin định danh tài khoản (Lấy dữ liệu từ file config)
            WebElement emailField = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("i0116")));
            emailField.sendKeys(username);

            WebElement nextButton = wait.until(ExpectedConditions.elementToBeClickable(By.id("idSIButton9")));
            nextButton.click();
            Thread.sleep(2000); 

            // 3. Nhập thông tin xác thực bảo mật (Lấy dữ liệu từ file config)
            WebElement passwordField = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("i0118")));
            passwordField.sendKeys(password);

            WebElement signInButton = wait.until(ExpectedConditions.elementToBeClickable(By.id("idSIButton9")));
            signInButton.click();

            // 4. Đợi xác thực đa yếu tố (MFA)
            System.out.println("[WAIT] Hệ thống đang đợi xác thực Multi-Factor Authentication (MFA) trên thiết bị di động...");
            Thread.sleep(20000); 

            // Khử màn hình "Stay Signed In"
            try {
                WebElement staySignedInButton = shortWait.until(ExpectedConditions.elementToBeClickable(By.id("idSIButton9")));
                staySignedInButton.click();
                System.out.println("[INFO] Đã xác nhận bỏ qua màn hình Duy trì đăng nhập.");
            } catch (Exception e) {
                System.out.println("[INFO] Giao diện Duy trì đăng nhập không xuất hiện.");
            }

            // Kiểm tra và xử lý điều hướng trung gian
            try {
                WebElement finalLoginBtn = shortWait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//a[contains(text(),'Đăng nhập')] | //button[contains(text(),'Đăng nhập')] | //a[contains(@href,'Login')]")
                ));
                finalLoginBtn.click();
            } catch (Exception e) {
                System.out.println("[INFO] Truy cập trực tiếp Dashboard thành công.");
            }

            // Xác minh đăng nhập thành công
            WebElement userProfileName = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//span[contains(text(),'thach.')] | //*[contains(@class,'user-name')] | //a[contains(@class,'nav-link')]//span")
            ));
            System.out.println("[SUCCESS] Đăng nhập thành công. Tài khoản hiện hành: " + userProfileName.getText());
            Thread.sleep(3000); 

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
                System.out.println("----------------------------------------------------------------------------------------------------------------------------------------");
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