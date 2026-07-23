package User_Management_Test;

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


public class CreateUser_Test {

    private static final Properties prop = new Properties();

    public static void main(String[] args) {

        // Bước 1: Nạp cấu hình hệ thống từ file config.properties.
        loadConfig();

        // Bước 2: Đọc thông tin đăng nhập
        String username = prop.getProperty("VLU_USERNAME").trim();
        String password = prop.getProperty("VLU_PASSWORD").trim();

        // Tạo mã định danh duy nhất cho dữ liệu kiểm thử để tránh trùng lặp.
        String uniqueId = String.valueOf(System.currentTimeMillis() / 100000);
        String testMaGV = "GV" + uniqueId;
        String testTenGV = "Giảng Viên Kiểm Thử " + uniqueId;
        String testEmail = "automation." + uniqueId + "@vanlanguni.vn";

        // Cấu hình trình duyệt Chrome trước khi khởi tạo WebDriver.
        ChromeOptions options = new ChromeOptions();
        options.setAcceptInsecureCerts(true);
        options.addArguments("--remote-allow-origins=*");

        // Khởi tạo ChromeDriver và mở rộng cửa sổ trình duyệt.
        WebDriver driver = new ChromeDriver(options);
        driver.manage().window().maximize();

        // Khởi tạo các đối tượng chờ cho các tình huống đồng bộ giao diện.
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(60));
        WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(3));

        // Khởi tạo JavascriptExecutor để tương tác với các phần tử bị ẩn hoặc khó click.
        JavascriptExecutor js = (JavascriptExecutor) driver;

        try {
            // ================================================================
            // PHASE 1: ĐĂNG NHẬP HỆ THỐNG
            // ================================================================
            System.out.println("[INFO] Bắt đầu tiến trình đăng nhập hệ thống.");

            // Truy cập trực tiếp trang đăng nhập của hệ thống.
            driver.get("https://cntttest.vanlanguni.edu.vn:18081/Phancong02/Account/Login");

            // Chọn phương thức đăng nhập thông qua tài khoản Văn Lang/Microsoft.
            WebElement vluLoginButton = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//a[contains(@href, 'Challenge')] "
                            + "| //button[contains(., 'Văn Lang')] "
                            + "| //a[contains(., 'Đăng nhập')] "
                            + "| //button[@type='submit']")
            ));
            vluLoginButton.click();

            // Nhập email tài khoản Microsoft.
            WebElement emailField = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.id("i0116"))
            );
            emailField.sendKeys(username);

            // Chuyển sang bước nhập mật khẩu.
            WebElement nextButton = wait.until(
                    ExpectedConditions.elementToBeClickable(By.id("idSIButton9"))
            );
            nextButton.click();

            // Chờ giao diện Microsoft hiển thị trường mật khẩu.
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

            // Chờ người dùng xác nhận MFA/OTP trên thiết bị di động.
            System.out.println("[WAIT] Đang chờ xác nhận MFA trên thiết bị di động...");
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

            // Xử lý bước điều hướng đăng nhập trung gian của hệ thống nếu phát sinh.
            try {
                WebElement finalLoginButton = shortWait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//a[contains(text(),'Đăng nhập')] "
                                + "| //button[contains(text(),'Đăng nhập')] "
                                + "| //a[contains(@href,'Login')]")
                ));
                finalLoginButton.click();
            } catch (Exception e) {
                System.out.println("[INFO] Người dùng đã được điều hướng trực tiếp đến trang chính.");
            }

            // Xác minh đăng nhập thành công thông qua thông tin người dùng hiển thị trên giao diện.
            WebElement userProfileName = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//span[contains(text(),'thach.')] "
                            + "| //*[contains(@class,'user-name')] "
                            + "| //a[contains(@class,'nav-link')]//span")
            ));

            System.out.println("[SUCCESS] Đăng nhập thành công. Tài khoản hiện hành: "
                    + userProfileName.getText());

            // Chờ Dashboard tải hoàn tất trước khi điều hướng sang phân hệ khác.
            Thread.sleep(3000);

            // ================================================================
            // PHASE 2: ĐIỀU HƯỚNG ĐẾN PHÂN HỆ QUẢN LÝ NGƯỜI DÙNG
            // ================================================================
            System.out.println("[INFO] Đang điều hướng đến phân hệ Quản lý người dùng.");

            // Truy cập trực tiếp trang danh sách người dùng.
            driver.get("https://cntttest.vanlanguni.edu.vn:18081/Phancong02/User");

            // Xác minh bảng danh sách người dùng đã được tải thành công.
            WebElement userTable = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.id("tblUser"))
            );

            if (userTable.isDisplayed()) {
                System.out.println("[SUCCESS] Bảng danh sách người dùng đã được tải thành công.");
            }

            Thread.sleep(2000);

            // ================================================================
            // PHASE 3: KIỂM THỬ CHỨC NĂNG THÊM MỚI NGƯỜI DÙNG
            // ================================================================
            System.out.println("[INFO] Bắt đầu kiểm thử chức năng Thêm mới người dùng.");

            // Bước 1: Mở biểu mẫu thêm mới người dùng.
            WebElement createButton = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//button[contains(@class,'createNew')] "
                            + "| //button[contains(.,'Thêm người dùng')]")
            ));
            createButton.click();

            // Bước 2: Chờ biểu mẫu thêm mới hiển thị.
            WebElement userForm = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.id("user-form"))
            );

            Thread.sleep(1500);

            // Bước 3: Nhập dữ liệu người dùng vào các trường bắt buộc.
            userForm.findElement(By.id("staff_id")).sendKeys(testMaGV);
            userForm.findElement(By.id("full_name")).sendKeys(testTenGV);
            userForm.findElement(By.id("email")).sendKeys(testEmail);

            // Bước 4: Thiết lập loại giảng viên bằng JavaScript do Select2 ẩn phần tử select gốc.
            js.executeScript(
                    "var s = document.getElementById('type');"
                            + "s.value = 'CH';"
                            + "s.dispatchEvent(new Event('change'));"
            );
            System.out.println("[INFO] Đã chọn loại giảng viên: Cơ hữu.");

            Thread.sleep(1000);

            // Bước 5: Thiết lập vai trò người dùng bằng JavaScript.
            js.executeScript(
                    "var s = document.getElementById('role_id');"
                            + "s.value = 'b8046948-0910-41f4-a79d-9474126fce12';"
                            + "s.dispatchEvent(new Event('change'));"
            );
            System.out.println("[INFO] Đã chọn vai trò: Giảng viên.");

            Thread.sleep(1000);

            // Bước 6: Gửi biểu mẫu thêm mới người dùng.
            WebElement saveButton = userForm.findElement(
                    By.xpath(".//button[@type='submit' and contains(.,'Lưu')]")
            );
            js.executeScript("arguments[0].click();", saveButton);

            System.out.println("[INFO] Đã gửi yêu cầu lưu dữ liệu người dùng.");

            // Bước 7: Xác minh hệ thống hiển thị thông báo tạo người dùng thành công.
            WebElement toastMessage = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.className("toast-success"))
            );

            System.out.println("[SUCCESS] Tạo mới người dùng thành công. Phản hồi hệ thống: "
                    + toastMessage.getText());

            // Chờ hệ thống hoàn tất cập nhật dữ liệu vào bảng danh sách.
            Thread.sleep(5000);
            

        } catch (Exception e) {
            // Ghi nhận chi tiết lỗi nếu kịch bản kiểm thử bị gián đoạn.
            System.err.println("[ERROR] Tiến trình kiểm thử bị gián đoạn: " + e.getMessage());
            e.printStackTrace();

        } finally {
            // Đóng trình duyệt và giải phóng tài nguyên WebDriver.
            driver.quit();
            System.out.println("[INFO] Đã đóng WebDriver. Kết thúc kiểm thử.");
        }
    }

    /**
     * Đọc dữ liệu cấu hình từ file config.properties.
     *
     * <p>Hệ thống lần lượt tìm file tại thư mục gốc của project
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

