package controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.AVLTree;
import util.FileHandler;
@WebServlet("/search")
public class DictionaryServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private AVLTree tree;

//    @Override
//    public void init() throws ServletException {
//        tree = new AVLTree();
//        String idxPath = "D:\\dict\\en_vi.idx"; 
//        String dictDzPath = "D:\\dict\\en_vi.dict.dz";
//        FileHandler.loadStarDict(tree, idxPath, dictDzPath);
//    }
    @Override
    public void init() throws ServletException {
        // 1. Khởi tạo cây AVL
        tree = new model.AVLTree();
        
        // 2. Đường dẫn file (Bạn hãy đảm bảo đường dẫn này đúng với máy của mình)
        String idxPath = "D:\\dict\\en_vi.idx"; 
        String dictDzPath = "D:\\dict\\en_vi.dict.dz";
        
        // 3. Nạp dữ liệu từ file vào cây
        System.out.println("Đang nạp từ điển vào hệ thống...");
        util.FileHandler.loadStarDict(tree, idxPath, dictDzPath);
        
        // 4. DÒNG QUAN TRỌNG NHẤT:
        // Lưu cây AVL vào ServletContext để các Servlet khác (như GameServlet) có thể lấy dùng
        getServletContext().setAttribute("dictionaryTree", tree);
        
        System.out.println(">>> Hệ thống từ điển đã sẵn sàng và được chia sẻ toàn cục!");
    }
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String word = request.getParameter("word");
        String result = null;
        long duration = 0;

        if (word != null && !word.trim().isEmpty()) {
            word = word.trim();
            long startTime = System.nanoTime();
            result = tree.search(word);
            long endTime = System.nanoTime();
            duration = endTime - startTime;

            // Xử lý lịch sử tìm kiếm trong Session
            HttpSession session = request.getSession();
            List<String> history = (List<String>) session.getAttribute("history");
            if (history == null) history = new ArrayList<>();
            if (!history.contains(word)) history.add(0, word);
            if (history.size() > 10) history.remove(history.size() - 1); // Giới hạn 10 từ
            session.setAttribute("history", history);
        }

        request.setAttribute("word", word);
        request.setAttribute("result", result);
        request.setAttribute("time", duration);
        request.getRequestDispatcher("index.jsp").forward(request, response);
    }
}