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
 * Kịch bản Kiểm thử Tự động: Thống kê số giờ quy đổi giảng viên.
 * Luồng 1: Thống kê theo Học kỳ (Mặc định) -> Chọn học kỳ 777 -> Thu thập 3 Tab.
 * Luồng 2: Chuyển sang Năm học -> Chọn năm học (2027 - 2030) -> Thu thập 3 Tab.
 */
public class Remuneration_Statistics_Test {

    
        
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
            Thread.sleep(3000);

            // =================================================================
            // LUỒNG XỬ LÝ 1: THỐNG KÊ THEO HỌC KỲ (777)
            // =================================================================
            System.out.println("\n========================================================");
            System.out.println("LUỒNG 1: THỐNG KÊ THEO HỌC KỲ");
            System.out.println("========================================================");

            System.out.println("[INFO] Hệ thống mặc định chọn sẵn 'Học kỳ'. Tiến hành cấu hình bộ lọc con...");

            // 1.1 Chọn Học kỳ -> 777 (Định vị an toàn qua nhãn chữ kế cận)
            selectDropdownByLabel(wait, "Học kỳ:", "777");
            Thread.sleep(1500);

            // 1.2 Chọn Ngành -> Công nghệ thông tincong nghe
            selectDropdownByLabel(wait, "Ngành:", "Công nghệ thông tin");
            Thread.sleep(3000); // Chờ đồ thị render hoàn chỉnh

            // Thu thập dữ liệu 3 Tab cho Học kỳ
            extractAllTabsData(driver, wait);

            // =================================================================
            // LUỒNG XỬ LÝ 2: THỐNG KÊ THEO NĂM HỌC (2027 - 2030)
            // =================================================================
            System.out.println("\n========================================================");
            System.out.println("LUỒNG 2: THỐNG KÊ THEO NĂM HỌC");
            System.out.println("========================================================");

            // 2.1 Click ô "Thống kê theo" để chuyển đổi sang -> Năm học
            selectDropdownByLabel(wait, "Thống kê theo:", "Năm học");
            System.out.println("[INFO] Đang hoán đổi trường nhập liệu sang Năm học...");
            Thread.sleep(2500); // Chờ DOM thay đổi hoàn toàn giao diện, ẩn Học kỳ và hiện Năm học

            // 2.2 SỬA LỖI: Chọn Năm học -> 2027 - 2030 (Định vị chuẩn xác dựa vào thẻ label hiển thị)
            selectDropdownByLabel(wait, "Năm học:", "2027 - 2030");
            Thread.sleep(1500);

            // 2.3 Chọn Ngành -> Công nghệ thông tincong nghe
            selectDropdownByLabel(wait, "Ngành:", "Công nghệ thông tin");
            Thread.sleep(3000); // Chờ ma trận đồ thị render lại dữ liệu mới

            // Thu thập dữ liệu 3 Tab cho Năm học
            extractAllTabsData(driver, wait);

        } catch (Exception e) {
            System.err.println("[CRITICAL ERROR] Kịch bản kiểm thử bị gián đoạn: " + e.getMessage());
            e.printStackTrace();
        } finally {
            driver.quit();
            System.out.println("[INFO] Đã đóng trình duyệt, giải phóng WebDriver.");
        }
    }

    /**
     * Hàm hỗ trợ chọn Select2 cực kỳ an toàn dựa trên thẻ Label hiển thị trực quan (Tránh lỗi tranh chấp phần tử ẩn/hiện)
     */
    private static void selectDropdownByLabel(WebDriverWait wait, String labelText, String targetValue) throws InterruptedException {
        // Tìm thẻ label có chứa đoạn chữ chỉ định, sau đó đi tìm thẻ span select2 hiển thị ngay cùng cấp kế cận
        WebElement dropdown = wait.until(ExpectedConditions.elementToBeClickable(
            By.xpath("//label[contains(text(),'" + labelText + "')]/..//span[contains(@class,'select2-selection--single')]")
        ));
        dropdown.click();
        Thread.sleep(1000);
        
        // Chọn giá trị tương ứng trong danh sách kết quả đang mở
        WebElement option = wait.until(ExpectedConditions.elementToBeClickable(
            By.xpath("//ul[contains(@id,'results')]//li[text()='" + targetValue + "' or contains(.,'" + targetValue + "')]")
        ));
        option.click();
        System.out.println("[SUCCESS] Đã chọn thuộc tính [" + labelText + "] -> " + targetValue);
    }

    /**
     * Phương thức duyệt tuần tự qua 3 Tab, chờ đồng bộ DOM và trích xuất thông tin.
     */
    private static void extractAllTabsData(WebDriver driver, WebDriverWait wait) throws InterruptedException {
        // --- TAB 1: BIỂU ĐỒ ---
        System.out.println("\n--- [DỮ LIỆU TAB: BIỂU ĐỒ] ---");
        driver.findElement(By.xpath("//a[contains(.,'Biểu đồ')] | //li[contains(.,'Biểu đồ')]")).click();
        Thread.sleep(1500);
        try {
            WebElement infoText = driver.findElement(By.xpath("//*[contains(text(),'Số giảng viên:') or contains(.,'Tổng số giờ')]"));
            System.out.println("Thông số chung: " + infoText.getText().trim());
        } catch (Exception e) {
            System.out.println("[INFO] Không tìm thấy dòng text tổng hợp của biểu đồ.");
        }

        // --- TAB 2: BẢNG BIỂU ---
        System.out.println("\n--- [DỮ LIỆU TAB: BẢNG BIỂU] ---");
        WebElement tableTab = wait.until(ExpectedConditions.elementToBeClickable(
            By.xpath("//a[contains(.,'Bảng biểu')] | //li[contains(.,'Bảng biểu')]")
        ));
        tableTab.click();
        
        Thread.sleep(2500); 
        
        List<WebElement> rows = driver.findElements(By.xpath("//div[contains(@class,'tab-pane') and contains(@class,'active')]//table//tbody//tr | //table[contains(@class,'table')]//tbody//tr"));
        
        if (rows.isEmpty() || (rows.size() == 1 && (rows.get(0).getText().contains("No data") || rows.get(0).getText().isEmpty()))) {
            System.out.println("[INFO] Tab Bảng biểu trống hoặc đang tải dữ liệu.");
        } else {
            System.out.println("Tìm thấy " + rows.size() + " hàng dữ liệu (In tối đa 5 dòng):");
            for (int i = 0; i < Math.min(rows.size(), 5); i++) {
                System.out.println(" Hàng " + (i + 1) + ": " + rows.get(i).getText().replace("\n", " | ").trim());
            }
        }

        // --- TAB 3: CHI TIẾT ---
        System.out.println("\n--- [DỮ LIỆU TAB: CHI TIẾT] ---");
        WebElement detailTab = wait.until(ExpectedConditions.elementToBeClickable(
            By.xpath("//a[contains(.,'Chi tiết')] | //li[contains(.,'Chi tiết')]")
        ));
        detailTab.click();
        
        Thread.sleep(2500);
        List<WebElement> details = driver.findElements(By.xpath("//div[contains(@class,'tab-pane') and contains(@class,'active')]//table//tbody//tr | //div[contains(@class,'detail')]//table//tbody//tr"));
        
        if (details.isEmpty() || (details.size() == 1 && (details.get(0).getText().contains("No data") || details.get(0).getText().isEmpty()))) {
            System.out.println("[INFO] Tab Chi tiết trống hoặc chưa có bản ghi dữ liệu.");
        } else {
            System.out.println("Tìm thấy " + details.size() + " hàng dữ liệu (In tối đa 5 dòng):");
            for (int i = 0; i < Math.min(details.size(), 5); i++) {
                System.out.println(" Bản ghi " + (i + 1) + ": " + details.get(i).getText().replace("\n", " | ").trim());
            }
        }
        System.out.println("--------------------------------------------------------");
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