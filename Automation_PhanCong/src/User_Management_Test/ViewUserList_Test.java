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
import java.util.List;
import java.util.Properties;

public class ViewUserList_Test {

    // Lưu trữ các thông tin cấu hình được đọc từ file config.properties.
    private static final Properties prop = new Properties();

    public static void main(String[] args) {

        // Nạp thông tin cấu hình trước khi thực hiện kiểm thử.
        loadConfig();

        // Đọc thông tin đăng nhập và loại bỏ khoảng trắng thừa.
        String username = prop.getProperty("VLU_USERNAME").trim();
        String password = prop.getProperty("VLU_PASSWORD").trim();

        // Cấu hình trình duyệt Chrome cho môi trường kiểm thử.
        ChromeOptions options = new ChromeOptions();
        options.setAcceptInsecureCerts(true);
        options.addArguments("--remote-allow-origins=*");

        // Khởi tạo WebDriver và mở rộng cửa sổ trình duyệt.
        WebDriver driver = new ChromeDriver(options);
        driver.manage().window().maximize();

        // Khởi tạo thời gian chờ cho các thao tác đồng bộ với giao diện.
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(60));
        WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(3));

        // Hỗ trợ tương tác với các phần tử cần thực thi JavaScript.
        JavascriptExecutor js = (JavascriptExecutor) driver;

        try {
            // ==================== ĐĂNG NHẬP HỆ THỐNG ====================
            System.out.println("[INFO] Bắt đầu kiểm thử chức năng Đăng nhập.");

            // Truy cập trang đăng nhập của hệ thống.
            driver.get("https://cntttest.vanlanguni.edu.vn:18081/Phancong02/Account/Login");

            // Chọn phương thức đăng nhập bằng tài khoản Văn Lang/Microsoft.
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

            // Chờ người dùng xác thực MFA trên thiết bị di động.
            System.out.println("[WAIT] Đang chờ xác nhận MFA trên thiết bị di động...");
            Thread.sleep(20000);

            // Xử lý màn hình duy trì trạng thái đăng nhập nếu xuất hiện.
            try {
                WebElement staySignedInButton = shortWait.until(
                        ExpectedConditions.elementToBeClickable(By.id("idSIButton9"))
                );
                staySignedInButton.click();
                System.out.println("[INFO] Đã xử lý màn hình duy trì trạng thái đăng nhập.");

            } catch (Exception e) {
                System.out.println("[INFO] Không xuất hiện màn hình duy trì trạng thái đăng nhập.");
            }

            // Xử lý bước điều hướng trung gian nếu hệ thống yêu cầu.
            try {
                WebElement finalLoginButton = shortWait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//a[contains(text(),'Đăng nhập')] "
                                + "| //button[contains(text(),'Đăng nhập')] "
                                + "| //a[contains(@href,'Login')]")
                ));
                finalLoginButton.click();

            } catch (Exception e) {
                System.out.println("[INFO] Người dùng đã được điều hướng trực tiếp đến Dashboard.");
            }

            // Xác minh đăng nhập thành công thông qua thông tin người dùng hiển thị.
            WebElement userProfileName = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//span[contains(text(),'thach.')] "
                            + "| //*[contains(@class,'user-name')] "
                            + "| //a[contains(@class,'nav-link')]//span")
            ));

            System.out.println("[SUCCESS] Đăng nhập thành công. Tài khoản hiện hành: "
                    + userProfileName.getText());

            // Chờ trang chính tải hoàn tất trước khi chuyển sang phân hệ khác.
            Thread.sleep(4000);

            // ==================== XEM DANH SÁCH NGƯỜI DÙNG ====================
            System.out.println("[INFO] Bắt đầu kiểm thử chức năng Xem danh sách người dùng.");

            // Truy cập trực tiếp trang Quản lý người dùng.
            driver.get("https://cntttest.vanlanguni.edu.vn:18081/Phancong02/User");
            System.out.println("[INFO] Đã điều hướng đến phân hệ Quản lý người dùng.");

            // Chờ bảng danh sách người dùng hiển thị.
            WebElement userTable = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.id("tblUser"))
            );

            // Xác minh bảng dữ liệu hiển thị trên giao diện.
            if (userTable.isDisplayed()) {
                System.out.println("[SUCCESS] Bảng danh sách người dùng đã hiển thị.");
            }

            // Chờ DataTable tải ít nhất một dòng dữ liệu hoặc thông báo không có dữ liệu.
            System.out.println("[INFO] Đang chờ dữ liệu được tải vào bảng...");
            wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//table[@id='tblUser']//tbody//tr")
            ));

            // Lấy tất cả các dòng dữ liệu hiện có trong bảng.
            List<WebElement> dataRows = driver.findElements(
                    By.xpath("//table[@id='tblUser']//tbody//tr")
            );

            // Kiểm tra trường hợp bảng không có dữ liệu.
            if (dataRows.size() == 1 && dataRows.get(0).getText().contains("No data available")) {
                System.out.println("[WARNING] Bảng đã tải nhưng chưa có dữ liệu người dùng.");

            } else {
                // Hiển thị thông tin các bản ghi tìm được trên Console.
                System.out.println("[SUCCESS] Tìm thấy " + dataRows.size()
                        + " bản ghi trên trang hiện tại.");

                System.out.println("------------------------------------------------------------------------------------------------------");
                System.out.printf("%-5s | %-18s | %-25s | %-12s | %-20s%n",
                        "STT", "MÃ GIẢNG VIÊN", "TÊN GIẢNG VIÊN", "LOẠI", "VAI TRÒ");
                System.out.println("------------------------------------------------------------------------------------------------------");

                int index = 1;

                // Duyệt từng dòng để trích xuất thông tin người dùng.
                for (WebElement row : dataRows) {

                    // Lấy danh sách các ô dữ liệu trong dòng hiện tại.
                    List<WebElement> cells = row.findElements(By.tagName("td"));

                    // Chỉ xử lý dòng có đủ số lượng cột theo cấu trúc bảng.
                    if (cells.size() >= 6) {
                        String maGV = cells.get(1).getText().trim();
                        String tenGV = cells.get(2).getText().trim();
                        String loaiGV = cells.get(4).getText().trim();
                        String roleGV = cells.get(5).getText().trim();

                        // In thông tin người dùng theo định dạng bảng trong Console.
                        System.out.printf("%-5d | %-18s | %-25s | %-12s | %-20s%n",
                                index, maGV, tenGV, loaiGV, roleGV);

                        index++;
                    }
                }

                System.out.println("------------------------------------------------------------------------------------------------------");
            }

            System.out.println("[SUCCESS] Kịch bản xem danh sách người dùng hoàn tất: PASSED.");

        } catch (Exception e) {
            // Ghi nhận lỗi nếu kịch bản kiểm thử không thể hoàn tất.
            System.err.println("[ERROR] Tiến trình kiểm thử bị gián đoạn: " + e.getMessage());
            e.printStackTrace();

        } finally {
            // Đóng trình duyệt và giải phóng tài nguyên WebDriver.
            driver.quit();
            System.out.println("[INFO] Đã đóng trình duyệt. Kết thúc phiên kiểm thử.");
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
