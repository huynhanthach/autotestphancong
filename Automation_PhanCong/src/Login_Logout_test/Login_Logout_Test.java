package Login_Logout_test;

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
import java.util.Properties;


public class Login_Logout_Test {

    private static final Properties prop = new Properties();

    public static void main(String[] args) {

        // Bước 1: Nạp dữ liệu cấu hình từ file config.properties.
        loadConfig();

        // Bước 2: Đọc thông tin đăng nhập và loại bỏ khoảng trắng không cần thiết.
        String username = prop.getProperty("VLU_USERNAME").trim();
        String password = prop.getProperty("VLU_PASSWORD").trim();

        // Cấu hình Chrome trước khi khởi tạo WebDriver.
        ChromeOptions options = new ChromeOptions();
        options.setAcceptInsecureCerts(true);
        options.addArguments("--remote-allow-origins=*");

        // Khởi tạo trình duyệt Chrome và thiết lập trạng thái hiển thị.
        WebDriver driver = new ChromeDriver(options);
        driver.manage().window().maximize();

        // Khởi tạo các đối tượng hỗ trợ chờ phần tử xuất hiện trên giao diện.
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(60));
        WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(3));

        // Khởi tạo JavascriptExecutor để xử lý các phần tử khó click trực tiếp.
        JavascriptExecutor js = (JavascriptExecutor) driver;

        try {
            // ================================================================
            // PHASE 1: KIỂM THỬ CHỨC NĂNG ĐĂNG NHẬP
            // ================================================================
            System.out.println("[INFO] Bắt đầu kiểm thử chức năng Đăng nhập.");

            // Truy cập trang đăng nhập của hệ thống.
            driver.get("https://cntttest.vanlanguni.edu.vn:18081/Phancong02/Account/Login");

            // Nhấn nút điều hướng đến cổng đăng nhập tài khoản Văn Lang/Microsoft.
            WebElement vluLoginButton = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//a[contains(@href, 'Challenge')] "
                            + "| //button[contains(., 'Văn Lang')] "
                            + "| //a[contains(., 'Đăng nhập')] "
                            + "| //button[@type='submit']")
            ));
            vluLoginButton.click();

            // Nhập địa chỉ email tài khoản Văn Lang.
            WebElement emailField = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.id("i0116"))
            );
            emailField.sendKeys(username);

            // Chuyển sang bước nhập mật khẩu.
            WebElement nextButton = wait.until(
                    ExpectedConditions.elementToBeClickable(By.id("idSIButton9"))
            );
            nextButton.click();

            // Chờ giao diện Microsoft chuyển sang bước xác thực mật khẩu.
            Thread.sleep(2000);

            // Nhập mật khẩu tài khoản.
            WebElement passwordField = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.id("i0118"))
            );
            passwordField.sendKeys(password);

            // Gửi yêu cầu đăng nhập.
            WebElement signInButton = wait.until(
                    ExpectedConditions.elementToBeClickable(By.id("idSIButton9"))
            );
            signInButton.click();

            // Chờ người dùng hoàn tất xác thực đa yếu tố MFA trên thiết bị di động.
            System.out.println("[WAIT] Đang chờ xác thực MFA trên Microsoft Authenticator...");
            Thread.sleep(20000);

            // Xử lý màn hình “Stay signed in?” nếu Microsoft hiển thị.
            try {
                WebElement staySignedInButton = shortWait.until(
                        ExpectedConditions.elementToBeClickable(By.id("idSIButton9"))
                );
                staySignedInButton.click();
                System.out.println("[INFO] Đã xử lý màn hình duy trì trạng thái đăng nhập.");
            } catch (Exception e) {
                System.out.println("[INFO] Không xuất hiện màn hình duy trì trạng thái đăng nhập.");
            }

            // Xử lý nút đăng nhập trung gian của hệ thống nếu có.
            try {
                WebElement finalLoginButton = shortWait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//a[contains(text(),'Đăng nhập')] "
                                + "| //button[contains(text(),'Đăng nhập')] "
                                + "| //a[contains(@href,'Login')]")
                ));
                finalLoginButton.click();
            } catch (Exception e) {
                System.out.println("[INFO] Người dùng đã được chuyển trực tiếp đến Dashboard.");
            }

            // Xác minh đăng nhập thành công thông qua thông tin tài khoản trên thanh điều hướng.
            WebElement userProfileName = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//span[contains(text(),'thach.')] "
                            + "| //*[contains(@class,'user-name')] "
                            + "| //a[contains(@class,'nav-link')]//span")
            ));

            System.out.println("[SUCCESS] Đăng nhập thành công. Tài khoản hiện hành: "
                    + userProfileName.getText());

            // Chờ trang Dashboard tải hoàn tất.
            Thread.sleep(4000);

            // ================================================================
            // PHASE 2: KIỂM THỬ CHỨC NĂNG ĐĂNG XUẤT
            // ================================================================
            System.out.println("[INFO] Bắt đầu kiểm thử chức năng Đăng xuất.");

            // Mở menu thông tin người dùng ở góc phải thanh điều hướng.
            WebElement userDropdown = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//a[contains(@class,'dropdown-user')] "
                            + "| //*[contains(@class,'user-nav')] "
                            + "| //a[contains(@data-bs-toggle,'dropdown')]")
            ));

            // Sử dụng JavaScript click để tránh lỗi phần tử bị che hoặc không tương tác được.
            js.executeScript("arguments[0].click();", userDropdown);
            System.out.println("[INFO] Đã mở menu thông tin người dùng.");

            Thread.sleep(2000);

            // Chọn chức năng Đăng xuất từ menu người dùng.
            WebElement logoutButton = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//a[contains(@href, 'SignOut')] "
                            + "| //a[contains(.,'Đăng xuất')] "
                            + "| //span[contains(text(),'Đăng xuất')]/..")
            ));

            js.executeScript("arguments[0].click();", logoutButton);
            System.out.println("[INFO] Đã gửi yêu cầu đăng xuất hệ thống.");

            // Chờ hệ thống hoàn tất xử lý đăng xuất.
            Thread.sleep(4000);

            // Xác minh người dùng đã được điều hướng về trang đăng nhập.
            wait.until(ExpectedConditions.urlContains("Login"));
            System.out.println("[SUCCESS] Đăng xuất thành công. Phiên làm việc đã được kết thúc.");

        } catch (Exception e) {
            // Ghi nhận lỗi nếu quá trình kiểm thử bị gián đoạn.
            System.err.println("[ERROR] Kiểm thử thất bại: " + e.getMessage());
            e.printStackTrace();

        } finally {
            // Đóng trình duyệt và giải phóng tài nguyên WebDriver.
            driver.quit();
            System.out.println("[INFO] Đã đóng WebDriver. Kết thúc kiểm thử.");
        }
    }

    /**
     * Đọc file config.properties chứa thông tin cấu hình và tài khoản kiểm thử.
     *
     * <p>Phương thức sẽ kiểm tra lần lượt tại thư mục gốc của project
     * và thư mục src.</p>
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
