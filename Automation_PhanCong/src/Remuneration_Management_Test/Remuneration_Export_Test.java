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

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.Properties;

// Thư viện Apache POI dùng để đọc file Excel
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/**
 * @className: Remuneration_Export_Test
 * @description: Kịch bản kiểm thử tự động phân hệ Thù lao giảng viên.
 * Thực hiện: Vào trang -> Chọn học kỳ 777 -> In bảng -> Tìm kiếm Jesus -> Export Excel -> Đọc file & In nội dung.
 */
public class Remuneration_Export_Test {

    private static final Properties prop = new Properties();

    public static void main(String[] args) {
        
        // =================================================================
        // BƯỚC 1: KHỞI TẠO MÔI TRƯỜNG & THIẾT LẬP CHROME PROFILE
        // =================================================================
        loadConfig();
        
        ChromeOptions options = new ChromeOptions();
        options.setAcceptInsecureCerts(true); 
        options.addArguments("--remote-allow-origins=*");
        
        // Sử dụng profile chuyên biệt để giữ phiên đăng nhập hoạt động ổn định
        String userProfilePath = "C:\\Chrome\\ChromeAutomation";
        options.addArguments("--user-data-dir=" + userProfilePath);

        WebDriver driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        JavascriptExecutor js = (JavascriptExecutor) driver;

        try {
        	// =================================================================
            // GIAI ĐOẠN 1: TRUY CẬP TRANG LOGIN & XỬ LÝ XÁC THỰC TÀI KHOẢN
            // =================================================================
        	LoginByProChrome loginPage = new LoginByProChrome(driver);
            loginPage.executeLogin();

            // =================================================================
            // GIAI ĐOẠN 2: TRUY CẬP TRANG & THAY ĐỔI HỌC KỲ SANG 777
            // =================================================================
            System.out.println("\n============= [TIẾN TRÌNH 1: TRUY CẬP TRANG & CHỌN HỌC KỲ 777] =============");
            driver.get("https://cntttest.vanlanguni.edu.vn:18081/Phancong02/Remuneration");
            Thread.sleep(3000); // Chờ trang tải ban đầu

            // 💡 BƯỚC THÊM: Định vị thẻ Select2 bao ngoài của dropdown Học kỳ dựa trên class hoặc cấu trúc cha
            WebElement termDropdown = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(
                "//label[contains(text(),'Học kỳ')]/following-sibling::span[contains(@class,'select2')]" +
                " | //span[contains(@class,'select2-selection')]"
            )));
            termDropdown.click();
            System.out.println("[ACTION] Đã click mở dropdown chọn Học kỳ.");
            Thread.sleep(1500); // Chờ ô gõ search hiển thị

            // Tìm ô input gõ search của Select2 đang mở
            WebElement select2SearchInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(
                "//span[contains(@class,'select2-container--open')]//input[@class='select2-search__field']" +
                " | //input[contains(@class,'select2-search')]"
            )));
            
            select2SearchInput.sendKeys("777");
            Thread.sleep(1000);
            select2SearchInput.sendKeys(Keys.ENTER);
            System.out.println("[SUCCESS] Đã chọn học kỳ: [777]");
            Thread.sleep(3000); // Chờ dữ liệu bảng đồng bộ theo học kỳ 777

            System.out.println("[DATA] Danh sách thù lao của học kỳ 777 hiển thị ban đầu:");
            printTableData(driver);

            // =================================================================
            // GIAI ĐOẠN 3: TÌM KIẾM GIẢNG VIÊN "Jesus" & IN KẾT QUẢ TÌM KIẾM
            // =================================================================
            System.out.println("\n============= [TIẾN TRÌNH 2: TÌM KIẾM GIẢNG VIÊN 'Jesus'] =============");
            WebElement searchField = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(
                "//input[@type='search'] | //input[contains(@placeholder,'tìm kiếm')]"
            )));
            searchField.clear();
            searchField.sendKeys("Jesus");
            System.out.println("[ACTION] Đã nhập từ khóa tìm kiếm: [Jesus]");
            Thread.sleep(2000); // Chờ bảng lọc

            System.out.println("[DATA] Kết quả lọc hiển thị trên bảng:");
            printTableData(driver);

         // =================================================================
            // GIAI ĐOẠN 4: CLICK EXPORT EXCEL ĐỂ TẢI FILE XUỐNG
            // =================================================================
            System.out.println("\n============= [TIẾN TRÌNH 3: XUẤT FILE EXCEL] =============");
            
            // 4.1. Tìm và click nút thả xuống "Export"
            WebElement exportDropdownBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(
                "//button[contains(@class,'buttons-export')] | //button[contains(.,'Export')] | //button[contains(span/text(), 'Export')]"
            )));
            exportDropdownBtn.click();
            System.out.println("[ACTION] Đã click mở dropdown Export.");
            Thread.sleep(1500); // Chờ menu dt-button-collection hiển thị hoàn toàn

            // 4.2. ĐÃ SỬA: Định vị trực tiếp nút Excel bằng class "buttons-excel" chuẩn HTML thực tế
            WebElement excelOption = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(
                "//div[contains(@class,'dt-button-collection')]//button[contains(@class,'buttons-excel')]" +
                " | //button[contains(@class,'buttons-excel')]"
            )));
            
            // Sử dụng JavascriptExecutor click để bảo đảm không lo bị che khuất
            js.executeScript("arguments[0].click();", excelOption);
            System.out.println("[SUCCESS] Đã chọn xuất file Excel. Đang chờ hệ thống tải file xuống...");
            Thread.sleep(5000); // Chờ 5 giây bảo đảm file tải về thư mục Downloads hoàn tất

            // =================================================================
            // GIAI ĐOẠN 5: ĐỌC DỮ LIỆU TỪ FILE EXCEL ĐÃ TẢI VỀ
            // =================================================================
            System.out.println("\n============= [TIẾN TRÌNH 4: ĐỌC FILE EXCEL ĐÃ TẢI VỀ] =============");
            
            // Tìm file excel mới nhất có định dạng .xlsx trong thư mục Downloads của Windows
            String downloadDirPath = System.getProperty("user.home") + File.separator + "Downloads";
            File latestExcelFile = getLatestFileWithExtension(downloadDirPath, ".xlsx");

            if (latestExcelFile != null) {
                System.out.println("[INFO] Tìm thấy file Excel vừa tải: " + latestExcelFile.getAbsolutePath());
                System.out.println("[DATA] Nội dung chi tiết trong file Excel:");
                readExcelAndPrint(latestExcelFile);
            } else {
                System.err.println("[ERROR] Không tìm thấy file Excel nào vừa được tải xuống trong thư mục Downloads!");
            }

            System.out.println("\n==================================================================");
            System.out.println("[SUCCESS] TOÀN BỘ CHU TRÌNH TEST THÙ LAO & ĐỌC FILE ĐÃ HOÀN THÀNH!");
            System.out.println("==================================================================\n");

        } catch (Exception e) {
            System.err.println("[CRITICAL ERROR] Kịch bản kiểm thử gặp lỗi: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (driver != null) {
                driver.quit();
            }
            System.out.println("[INFO] Đã giải phóng WebDriver và đóng Chrome an toàn.");
        }
    }

    /**
     * Quét cấu trúc lưới hiển thị (Table tbody) và ghi log ra console
     */
    private static void printTableData(WebDriver driver) {
        try {
            List<WebElement> rows = driver.findElements(By.xpath("//table//tbody//tr"));
            if (rows.isEmpty() || (rows.size() == 1 && (rows.get(0).getText().contains("Không tìm thấy") || rows.get(0).getText().contains("No data")))) {
                System.out.println("   -> [Status] Grid trống. Không tìm thấy thông tin thù lao.");
            } else {
                for (WebElement row : rows) {
                    String rowText = row.getText().trim().replace("\n", " | ");
                    if (!rowText.isEmpty()) {
                        System.out.println("   -> " + rowText);
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("   -> [WARNING] Gặp sự cố trong lúc đọc dữ liệu bảng.");
        }
    }

    /**
     * Tìm file có định dạng chỉ định mới nhất trong thư mục
     */
    private static File getLatestFileWithExtension(String dirPath, String extension) {
        File dir = new File(dirPath);
        File[] files = dir.listFiles((d, name) -> name.toLowerCase().endsWith(extension));
        if (files == null || files.length == 0) {
            return null;
        }
        
        File latestFile = files[0];
        for (int i = 1; i < files.length; i++) {
            if (files[i].lastModified() > latestFile.lastModified()) {
                latestFile = files[i];
            }
        }
        return latestFile;
    }

    /**
     * Đọc nội dung file Excel bằng Apache POI và in ra console
     */
    private static void readExcelAndPrint(File file) {
        try (FileInputStream fis = new FileInputStream(file);
             Workbook workbook = new XSSFWorkbook(fis)) {
            
            Sheet sheet = workbook.getSheetAt(0); // Đọc trang tính đầu tiên
            DataFormatter formatter = new DataFormatter();

            for (Row row : sheet) {
                StringBuilder rowData = new StringBuilder("   -> ");
                for (Cell cell : row) {
                    String cellValue = formatter.formatCellValue(cell);
                    rowData.append(cellValue).append("\t| ");
                }
                System.out.println(rowData.toString());
            }
        } catch (Exception e) {
            System.err.println("   -> [ERROR] Lỗi trong quá trình đọc nội dung file Excel: " + e.getMessage());
        }
    }

    /**
     * Nạp tập tin thuộc tính cấu hình hệ thống config.properties
     */
    private static void loadConfig() {
        try {
            FileInputStream fis = new FileInputStream("config.properties");
            prop.load(fis);
            fis.close();
            System.out.println("[INFO] Nạp tệp tin cấu hình tài khoản cục bộ thành công.");
        } catch (IOException e) {
            try {
                FileInputStream fis = new FileInputStream("src/config.properties");
                prop.load(fis);
                fis.close();
            } catch (IOException ex) {
                System.err.println("[WARNING] Hệ thống không tìm thấy file cấu hình 'config.properties'.");
            }
        }
    }
}