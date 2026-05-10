package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.AVLTree;
import model.Node;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/crossword")
public class GameServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // 1. Lấy đối tượng tree từ ServletContext (nơi đã khởi tạo lúc load file dữ liệu)
        // Nếu bạn khởi tạo tree ở một nơi khác, hãy đảm bảo tên attribute trùng khớp
        AVLTree tree = (AVLTree) getServletContext().getAttribute("dictionaryTree");

        if (tree == null || tree.getRoot() == null) {
            // Trường hợp cây chưa có dữ liệu, có thể điều hướng về trang chủ hoặc báo lỗi
            response.sendRedirect("index.jsp");
            return;
        }

        // 2. Tạo danh sách để chứa 5 từ ngẫu nhiên
        List<Node> gameWords = new ArrayList<>();
        
        // 3. Gọi hàm lấy từ ngẫu nhiên từ root
        // Bạn có thể thay đổi số lượng từ bằng cách sửa tham số cuối (ví dụ: 5 từ)
        tree.getRandomWords(tree.getRoot(), gameWords, 5);

        // 4. Đẩy danh sách từ lên request để index.jsp nhận được
        request.setAttribute("gameWords", gameWords);

        // 5. Chuyển hướng sang trang index.jsp để hiển thị giao diện game
        request.getRequestDispatcher("index.jsp").forward(request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        doGet(request, response);
    }
}