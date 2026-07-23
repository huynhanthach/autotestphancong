package Remuneration_Management_Test;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import Login_Logout_test.LoginByProChrome;

import java.io.FileInputStream;
import java.io.IOException;
import java.time.Duration;
import java.util.Properties;
import java.util.List;

/**
 * Kịch bản Kiểm thử Tự động: Kiểm tra bộ lọc Học hàm học vị & Cấp bậc.
 * Luồng: Đăng nhập -> Vào phân hệ -> Đọc & In thông tin cũ -> Gõ "777" -> Kiểm tra kết quả hiển thị.
 */
public class Lecturer_Filter_Test {

	private static final Properties prop = new Properties();

    public static void main(String[] args) {
        
        // =================================================================
        // BƯỚC 1: KHỞI TẠO & CẤU HÌNH MÔI TRƯỜNG
        // =================================================================
        loadConfig();
        String username = prop.getProperty("VLU_USERNAME").trim(); 
        String password = prop.getProperty("VLU_PASSWORD").trim();  

        ChromeOptions options = new ChromeOptions();
        options.setAcceptInsecureCerts(true); 
        options.addArguments("--remote-allow-origins=*");

        WebDriver driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(3));
        JavascriptExecutor js = (JavascriptExecutor) driver;

        try {
        	// =================================================================
            // GIAI ĐOẠN 1: TRUY CẬP TRANG LOGIN & XỬ LÝ XÁC THỰC TÀI KHOẢN
            // =================================================================
        	LoginByProChrome loginPage = new LoginByProChrome(driver);
            loginPage.executeLogin();

            // Điều hướng sang phân hệ Quản lý Giảng viên / Thù lao
            System.out.println("[INFO] Điều hướng tới phân hệ cấu hình bộ lọc giảng viên...");
            driver.get("https://cntttest.vanlanguni.edu.vn:18081/Phancong02/AcademicDegree"); 
            Thread.sleep(4000); // Chờ giao diện render hoàn chỉnh các ô bộ lọc nâng cao

            // =================================================================
            // GIAI ĐOẠN 2: KIỂM TRA TRANG HỌC HÀM, HỌC VỊ (/AcademicDegree)
            // =================================================================
            System.out.println("\n============= [PHÂN HỆ: HỌC HÀM, HỌC VỊ] =============");
            driver.get("https://cntttest.vanlanguni.edu.vn:18081/Phancong02/AcademicDegree");
            Thread.sleep(3000); // Chờ bảng render dữ liệu xong

            // 2.1. In dữ liệu mặc định của bảng Học hàm, học vị
            System.out.println("[DATA] Danh sách Học hàm, học vị mặc định:");
            printTableData(driver);

            // 2.2. Tìm ô input search của bảng Học hàm, học vị và gõ "777"
            WebElement searchFieldDegree = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(
                "//input[@type='search'] | //div[contains(@id,'_filter')]//input"
            )));
            searchFieldDegree.clear();
            searchFieldDegree.sendKeys("777");
            System.out.println("[ACTION] Đã nhập từ khóa lọc: 777");
            Thread.sleep(2000); // Chờ bảng lọc kết quả hiển thị

            // 2.3. In ra dữ liệu sau khi gõ 777
            System.out.println("[DATA] Kết quả hiển thị sau khi gõ '777':");
            printTableData(driver);

            // =================================================================
            // GIAI ĐOẠN 3: KIỂM TRA TRANG CẤP BẬC (/AcademicDegreeRank)
            // =================================================================
            System.out.println("\n============= [PHÂN HỆ: CẤP BẬC] =============");
            driver.get("https://cntttest.vanlanguni.edu.vn:18081/Phancong02/AcademicDegreeRank");
            Thread.sleep(3000); // Chờ bảng render dữ liệu xong

            // 3.1. In dữ liệu mặc định của bảng Cấp bậc
            System.out.println("[DATA] Danh sách Cấp bậc mặc định:");
            printTableData(driver);

            // 3.2. Tìm ô input search của bảng Cấp bậc và gõ "777"
            WebElement searchFieldRank = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(
                "//input[@type='search'] | //div[contains(@id,'_filter')]//input"
            )));
            searchFieldRank.clear();
            searchFieldRank.sendKeys("777");
            System.out.println("[ACTION] Đã nhập từ khóa lọc: 777");
            Thread.sleep(2000); // Chờ bảng lọc kết quả hiển thị

            // 3.3. In ra dữ liệu sau khi gõ 777
            System.out.println("[DATA] Kết quả hiển thị sau khi gõ '777':");
            printTableData(driver);

            System.out.println("\n==================================================================");
            System.out.println("[SUCCESS] Hoàn thành luồng in dữ liệu và gõ test '777' cho cả hai phân hệ.");
            System.out.println("==================================================================\n");

        } catch (Exception e) {
            System.err.println("[CRITICAL ERROR] Tiến trình kiểm thử bị gián đoạn: " + e.getMessage());
            e.printStackTrace();
        } finally {
            driver.quit();
            System.out.println("[INFO] Đã giải phóng tài nguyên WebDriver an toàn.");
        }
    }

    /**
     * Hàm phụ trợ: Quét qua tất cả các hàng <tr> trong thẻ <tbody> và in ra màn hình
     */
    private static void printTableData(WebDriver driver) {
        try {
            List<WebElement> rows = driver.findElements(By.xpath("//table//tbody//tr"));
            if (rows.isEmpty() || (rows.size() == 1 && rows.get(0).getText().contains("Không tìm thấy") || rows.get(0).getText().contains("No data"))) {
                System.out.println("   -> Bảng trống hoặc không tìm thấy dữ liệu phù hợp.");
            } else {
                for (WebElement row : rows) {
                    String rowText = row.getText().trim().replace("\n", " | ");
                    if (!rowText.isEmpty()) {
                        System.out.println("   -> " + rowText);
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("   -> [WARNING] Không thể đọc nội dung bảng tại thời điểm này.");
        }
    }

    private static void loadConfig() {
        try {
            FileInputStream fis = new FileInputStream("config.properties");
            prop.load(fis);
            fis.close();
            System.out.println("[INFO] Nạp tệp tin cấu hình hệ thống config.properties thành công.");
        } catch (IOException e) {
            try {
                FileInputStream fis = new FileInputStream("src/config.properties");
                prop.load(fis);
                fis.close();
            } catch (IOException ex) {
                System.err.println("[FATAL] Lỗi: Không tìm thấy file cấu hình 'config.properties' của dự án.");
            }
        }
    }
}