package util;

import java.io.*;
import java.util.zip.GZIPInputStream;
import model.AVLTree;
import java.nio.charset.StandardCharsets;

public class FileHandler {
    public static void loadStarDict(AVLTree tree, String idxPath, String dictDzPath) {
        try {
            File idxFile = new File(idxPath);
            File dictFile = new File(dictDzPath);

            if (!idxFile.exists()) {
                System.err.println("LỖI: Không tìm thấy file .idx"); return;
            }

            // 1. Giải nén file .dict.dz
            byte[] dictData;
            try (InputStream gzipIn = new GZIPInputStream(new FileInputStream(dictFile))) {
                dictData = gzipIn.readAllBytes();
            }

            // 2. Đọc file .idx 
            try (DataInputStream idxIn = new DataInputStream(new FileInputStream(idxFile))) {
                long readSize = 0;
                long fileSize = idxFile.length();
                int count = 0;

                while (readSize < fileSize) {
                    // Đọc từ tiếng Anh (kết thúc bằng \0)
                    ByteArrayOutputStream wordOut = new ByteArrayOutputStream();
                    byte b;
                    while ((b = idxIn.readByte()) != 0) {
                        wordOut.write(b);
                    }
                    String word = wordOut.toString(StandardCharsets.UTF_8).trim();
                    readSize += wordOut.size() + 1;

                    // Đọc Offset và Size
                    // Thử nghiệm với 4 byte (readInt). Nếu không được, bộ từ điển này dùng 8 byte (readLong)
                    int offset = idxIn.readInt();
                    int size = idxIn.readInt();
                    readSize += 8;

                    if (offset >= 0 && (offset + size) <= dictData.length) {
                        byte[] meaningBytes = new byte[size];
                        System.arraycopy(dictData, offset, meaningBytes, 0, size);
                        String meaning = new String(meaningBytes, StandardCharsets.UTF_8);
                        
                        // Loại bỏ ký tự điều khiển ở đầu nghĩa (đặc trưng StarDict)
                        if (meaning.length() > 0) {
                            tree.insert(word, meaning);
                            count++;
                        }
                    }
                }
                System.out.println(">>> ĐÃ NẠP " + count + " TỪ VÀO CÂY AVL THÀNH CÔNG!");
            }
        } catch (Exception e) {
            System.err.println("Lỗi: " + e.getMessage());
        }
    }
}


//package util;
//
//import java.io.*;
//import java.util.zip.GZIPInputStream;
//import model.AVLTree;
//import java.nio.charset.StandardCharsets;
//
//public class FileHandler {
//    public static void loadStarDict(AVLTree tree, String idxPath, String dictDzPath) {
//        try {
//            File idxFile = new File(idxPath);
//            File dictFile = new File(dictDzPath);
//
//            if (!idxFile.exists() || !dictFile.exists()) {
//                System.err.println("LỖI: Không tìm thấy file .idx hoặc .dict.dz tại ổ D");
//                return;
//            }
//
//            // 1. Giải nén toàn bộ file .dict.dz vào bộ nhớ
//            byte[] dictData;
//            try (InputStream gzipIn = new GZIPInputStream(new FileInputStream(dictFile))) {
//                dictData = gzipIn.readAllBytes();
//            }
//
//            // 2. Đọc file .idx
//            try (DataInputStream idxIn = new DataInputStream(new FileInputStream(idxFile))) {
//                long readSize = 0;
//                long fileSize = idxFile.length();
//
//                while (readSize < fileSize) {
//                    // Đọc từ tiếng Anh (kết thúc bằng \0)
//                    ByteArrayOutputStream wordOut = new ByteArrayOutputStream();
//                    byte b;
//                    while ((b = idxIn.readByte()) != 0) {
//                        wordOut.write(b);
//                    }
//                    String word = wordOut.toString(StandardCharsets.UTF_8);
//                    readSize += wordOut.size() + 1;
//
//                    // Đọc Offset (4 byte) và Size (4 byte)
//                    // Lưu ý: StarDict mặc định dùng Big-Endian, DataInputStream.readInt() đã hỗ trợ sẵn
//                    int offset = idxIn.readInt();
//                    int size = idxIn.readInt();
//                    readSize += 8;
//
//                    // 3. Trích xuất nghĩa
//                    if (offset >= 0 && (offset + size) <= dictData.length) {
//                        byte[] meaningBytes = new byte[size];
//                        System.arraycopy(dictData, offset, meaningBytes, 0, size);
//                        
//                        String meaning = new String(meaningBytes, StandardCharsets.UTF_8);
//                        
//                        // Làm sạch dữ liệu: Nghĩa StarDict thường bắt đầu bằng kiểu dữ liệu (m, g, t...)
//                        // Chúng ta cắt bỏ ký tự đầu nếu cần hoặc để nguyên
//                        tree.insert(word, meaning);
//                    }
//                }
//            }
//            System.out.println("NẠP THÀNH CÔNG DỮ LIỆU TỪ STARDICT!");
//        } catch (Exception e) {
//            System.err.println("Lỗi xử lý file từ điển: " + e.getMessage());
//            e.printStackTrace();
//        }
//    }
//}















//package util;
//
//import java.io.*;
//import java.nio.ByteBuffer;
//import java.nio.charset.StandardCharsets;
//import java.util.zip.GZIPInputStream;
//import model.AVLTree;
//
//public class FileHandler {
//    public static void loadStarDict(AVLTree tree, String idxPath, String dictDzPath) {
//        try (
//            DataInputStream idxIn = new DataInputStream(new FileInputStream(idxPath));
//            InputStream dictIn = new GZIPInputStream(new FileInputStream(dictDzPath))
//        ) {
//            // Đọc toàn bộ nội dung file dict đã giải nén vào bộ nhớ (vì file này thường lớn)
//            byte[] dictData = dictIn.readAllBytes();
//            
//            // Đọc file .idx
//            File idxFile = new File(idxPath);
//            long fileSize = idxFile.length();
//            long readSize = 0;
//
//            while (readSize < fileSize) {
//                // 1. Đọc từ tiếng Anh (kết thúc bằng ký tự null \0)
//                ByteArrayOutputStream wordStream = new ByteArrayOutputStream();
//                byte b;
//                while ((b = idxIn.readByte()) != 0) {
//                    wordStream.write(b);
//                }
//                String word = wordStream.toString(StandardCharsets.UTF_8);
//                readSize += wordStream.size() + 1;
//
//                // 2. Đọc offset (vị trí nghĩa) và size (độ dài nghĩa) - 4 byte mỗi cái
//                int offset = idxIn.readInt();
//                int size = idxIn.readInt();
//                readSize += 8;
//
//                // 3. Trích xuất nghĩa từ mảng dictData
//                if (offset + size <= dictData.length) {
//                    byte[] meaningBytes = new byte[size];
//                    System.arraycopy(dictData, offset, meaningBytes, 0, size);
//                    String meaning = new String(meaningBytes, StandardCharsets.UTF_8);
//                    
//                    // 4. Đưa vào cây AVL
//                    tree.insert(word, meaning);
//                }
//            }
//            System.out.println("Nạp dữ liệu từ StarDict thành công!");
//        } catch (Exception e) {
//            System.err.println("Lỗi nạp file StarDict: " + e.getMessage());
//            e.printStackTrace();
//        }
//    }
//}









//package util;
//
//import java.io.*;
//import java.nio.charset.StandardCharsets;
//import model.AVLTree;
//
//public class FileHandler {
//    public static void loadData(AVLTree tree, String filePath) {
//        try (BufferedReader br = new BufferedReader(
//                new InputStreamReader(new FileInputStream(filePath), StandardCharsets.UTF_8))) {
//            String line;
//            while ((line = br.readLine()) != null) {
//                String[] parts = line.split(":");
//                if (parts.length >= 2) {
//                    tree.insert(parts[0].trim(), parts[1].trim());
//                }
//            }
//        } catch (IOException e) {
//            System.err.println("Lỗi nạp file: " + e.getMessage());
//        }
//    }
//}