<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.List" %>
<%@ page import="model.*" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Hệ Thống Từ Điển AVL & Game</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/dist/css/all.min.css">
    <style>
        /* CSS GỐC CỦA BẠN */
        body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background: #f0f2f5; display: flex; justify-content: center; padding: 40px 20px; }
        .container { width: 700px; }
        .card { background: white; padding: 25px; border-radius: 12px; box-shadow: 0 4px 15px rgba(0,0,0,0.1); }
        h2 { color: #1a73e8; text-align: center; margin-bottom: 25px; }
        .search-form { display: flex; gap: 10px; margin-bottom: 20px; }
        input[type="text"] { flex: 1; padding: 12px; border: 2px solid #e8f0fe; border-radius: 8px; outline: none; font-size: 16px; }
        input[type="text"]:focus { border-color: #1a73e8; }
        .btn-search { padding: 10px 25px; background: #1a73e8; color: white; border: none; border-radius: 8px; cursor: pointer; font-weight: bold; transition: 0.3s; }
        .btn-search:hover { background: #1557b0; }
        
        /* Hiển thị kết quả tra từ */
        .result-container { background: #ffffff; border: 1px solid #dee2e6; border-radius: 10px; padding: 20px; margin-bottom: 20px; }
        .result-row { display: flex; align-items: center; margin-bottom: 10px; border-bottom: 1px solid #f1f1f1; padding-bottom: 10px; }
        .result-label { width: 120px; font-weight: bold; color: #5f6368; }
        .result-value { flex: 1; color: #202124; font-size: 18px; display: flex; align-items: center; }
        .vietnamese-meaning { color: #d93025; font-weight: bold; display: block; } 
        .speak-btn { background: #e8f0fe; border: 1px solid #1a73e8; color: #1a73e8; cursor: pointer; margin-left: 15px; padding: 5px 10px; border-radius: 5px; transition: 0.2s; font-size: 16px; }
        .speak-btn:hover { background: #1a73e8; color: white; }
        .pos-tag { display: inline-block; background: #fbbc05; color: #fff; padding: 2px 8px; border-radius: 4px; font-size: 14px; font-weight: bold; margin-top: 10px; margin-bottom: 5px; }
        .idiom-tag { display: inline-block; background: #34a853; color: #fff; padding: 2px 8px; border-radius: 4px; font-size: 14px; font-weight: bold; margin-top: 10px; }
        .meaning-item { margin-left: 15px; color: #202124; display: block; margin-bottom: 5px; line-height: 1.5; }
        .example-item { margin-left: 30px; color: #5f6368; font-style: italic; display: block; margin-bottom: 3px; }
        .time-info { font-size: 12px; color: #70757a; text-align: right; margin-top: 10px; font-style: italic; }
        .history { border-top: 1px solid #eee; padding-top: 15px; margin-top: 10px; }
        .history-title { font-size: 14px; color: #5f6368; margin-bottom: 10px; display: block; }
        .history a { text-decoration: none; color: #1a73e8; background: #f1f3f4; padding: 5px 12px; border-radius: 20px; display: inline-block; margin: 4px; font-size: 13px; transition: 0.2s; }

        /* CSS CHO 2 MENU BOX */
        .main-menu { display: flex; gap: 20px; margin-bottom: 30px; }
        .menu-box { 
            flex: 1; padding: 20px; background: white; border: 2px solid #edf2f7; border-radius: 16px; 
            text-align: center; cursor: pointer; transition: all 0.3s ease; box-shadow: 0 4px 6px rgba(0,0,0,0.02);
        }
        .menu-box:hover { transform: translateY(-3px); border-color: #1a73e8; }
        .menu-box.active { background: #1a73e8; border-color: #1a73e8; color: white; }
        .menu-box h3 { margin: 10px 0 5px; font-size: 17px; }
        .menu-box p { font-size: 12px; opacity: 0.8; margin: 0; }
        .menu-box.active h3, .menu-box.active p { color: white; }
        .icon-circle { width: 45px; height: 45px; background: #e8f0fe; border-radius: 50%; display: flex; align-items: center; justify-content: center; margin: 0 auto; font-size: 20px; }
        .menu-box.active .icon-circle { background: rgba(255,255,255,0.2); }

        /* CSS GAME */
        .word-card { background: #f8f9fa; padding: 15px; border-radius: 10px; margin-bottom: 15px; border-left: 5px solid #1a73e8; }
        .letter-box { width: 32px; height: 32px; text-align: center; border: 2px solid #1a73e8; margin-right: 4px; text-transform: uppercase; font-weight: bold; border-radius: 4px; font-size: 16px; }
        .correct { background-color: #d4edda !important; border-color: #28a745 !important; }
        .wrong { background-color: #f8d7da !important; border-color: #dc3545 !important; }
    </style>
</head>
<body>

<div class="container">
    <div class="main-menu">
        <div class="menu-box <%= request.getAttribute("gameWords") == null ? "active" : "" %>" onclick="location.href='index.jsp'">
            <div class="icon-circle">🔍</div>
            <h3>Tra Từ Điển</h3>
            <p>Tìm kiếm với cây AVL</p>
        </div>

        <div class="menu-box <%= request.getAttribute("gameWords") != null ? "active" : "" %>" onclick="location.href='crossword'">
            <div class="icon-circle">🎮</div>
            <h3>Trò Chơi</h3>
            <p>Game ô chữ ngẫu nhiên</p>
        </div>
    </div>

    <div class="card">
        
        <% if (request.getAttribute("gameWords") == null) { %>
            <h2>Từ Điển Anh - Việt</h2>
            <form class="search-form" action="search" method="get">
                <input type="text" id="wordInput" name="word" placeholder="Nhập từ tiếng Anh..." value="${word != null ? word : ''}" required>
                <button type="submit" class="btn-search">Tra cứu</button>
            </form>

            <% if (request.getAttribute("result") != null) { %>
                <div class="result-container">
                    <div class="result-row">
                        <div class="result-label">Từ vựng:</div>
                        <div class="result-value">
                            <strong id="wordToSpeak">${word}</strong>
                            <button class="speak-btn" onclick="speakWord()" title="Nghe phát âm">🔊 Nghe</button>
                        </div>
                    </div>
                    
                    <div class="result-row" style="align-items: flex-start;">
                        <div class="result-label">Nghĩa Việt:</div>
                        <div class="result-value vietnamese-meaning" style="font-weight: normal; font-size: 16px;">
                        <% 
                            String rawMeaning = (String)request.getAttribute("result");
                            if (rawMeaning != null) {
                                if (rawMeaning.length() > 0 && Character.isLowerCase(rawMeaning.charAt(0))) {
                                    rawMeaning = rawMeaning.substring(1);
                                }
                                String[] lines = rawMeaning.split("\n");
                                for (String line : lines) {
                                    line = line.trim();
                                    if (line.isEmpty()) continue;
                                    if (line.startsWith("*")) out.println("<div class='pos-tag'>" + line.substring(1).trim() + "</div>");
                                    else if (line.startsWith("!")) out.println("<div class='idiom-tag'>Thành ngữ: " + line.substring(1).trim() + "</div>");
                                    else if (line.startsWith("-")) out.println("<span class='meaning-item'>• " + line.substring(1).trim() + "</span>");
                                    else if (line.startsWith("=")) out.println("<span class='example-item'>- " + line.substring(1).trim().replace("+", " : ") + "</span>");
                                    else out.println("<div style='margin-left:5px; color:#444;'>" + line + "</div>");
                                }
                            }
                        %>
                        </div>
                    </div>
                    <div class="time-info">⏱ Tốc độ: ${time} nanoseconds</div>
                </div>
            <% } %>

            <div class="history">
                <strong class="history-title">Lịch sử tra cứu:</strong>
                <% 
                    List<String> history = (List<String>) session.getAttribute("history");
                    if (history != null && !history.isEmpty()) {
                        for (String h : history) {
                %>
                    <a href="search?word=<%= h %>"><%= h %></a>
                <%      }
                    } else { %>
                    <span style="color: #999; font-size: 13px;">Chưa có lịch sử.</span>
                <% } %>
            </div>
        <% } %>

        <% 
            List<model.Node> gameList = (List<model.Node>)request.getAttribute("gameWords");
            if (gameList != null) { 
        %>
            <h2 style="margin-bottom: 10px;">🧩 Trò Chơi Ô Chữ</h2>
            <p style="text-align: center; color: #666; margin-bottom: 25px;">Dựa vào nghĩa tiếng Việt để đoán từ tiếng Anh</p>
            <% 
                for (int i = 0; i < gameList.size(); i++) { 
                    model.Node n = gameList.get(i);
                    String hint = n.meaning.split("\n")[1].replaceAll("^[-*!]", "").trim();
            %>
                <div class="word-card">
                    <p><strong>Gợi ý <%= i+1 %>:</strong> <%= hint %></p>
                    <div class="inputs">
                        <% for (int j = 0; j < n.word.length(); j++) { %>
                            <input type="text" maxlength="1" class="letter-box" data-ans="<%= n.word.toUpperCase().charAt(j) %>">
                        <% } %>
                    </div>
                </div>
            <% } %>
            <button class="btn-search" style="width: 100%; margin-top: 10px;" onclick="checkResults()">Kiểm tra đáp án</button>
        <% } %>

    </div>
</div>

<script>
// Hàm phát âm của bạn
function speakWord() {
    const word = document.getElementById('wordToSpeak').innerText;
    if ('speechSynthesis' in window) {
        window.speechSynthesis.cancel();
        const utterance = new SpeechSynthesisUtterance(word);
        utterance.lang = 'en-US';
        window.speechSynthesis.speak(utterance);
    }
}

// Hàm kiểm tra Game
function checkResults() {
    const boxes = document.querySelectorAll('.letter-box');
    let allCorrect = true;
    boxes.forEach(box => {
        if (box.value.toUpperCase() === box.getAttribute('data-ans')) {
            box.classList.add('correct'); box.classList.remove('wrong');
        } else {
            box.classList.add('wrong'); box.classList.remove('correct');
            allCorrect = false;
        }
    });
    if (allCorrect) alert("Chúc mừng! Bạn đã thắng.");
}
</script>

</body>
</html>