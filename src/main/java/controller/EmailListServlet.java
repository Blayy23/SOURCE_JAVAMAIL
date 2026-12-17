package controller;

import java.io.IOException;
import javax.mail.MessagingException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import business.User;
import dao.UserDB;
import util.MailUtilGmail;
import util.MailUtilLocal; 

@WebServlet("/emailList")
public class EmailListServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");
        if (action == null) {
            action = "join";
        }

        String url = "/index.jsp";
        if (action.equals("join")) {
            url = "/index.jsp";
        } else if (action.equals("add")) {
            String firstName = request.getParameter("firstName");
            String lastName = request.getParameter("lastName");
            String email = request.getParameter("email");

            User user = new User(firstName, lastName, email);
            
            if (UserDB.emailExists(email)) {
                String message = "Email này đã tồn tại trong hệ thống. Vui lòng nhập email khác.";
                request.setAttribute("message", message);
                request.setAttribute("user", user);
                url = "/index.jsp";
            } else {
            UserDB.insert(user);
            request.setAttribute("user", user);

            // Gửi email chào mừng cho người dùng
            String to = email;
            String from = System.getenv("MAIL_USER");
            if (from == null || from.isEmpty()) {
                from = System.getProperty("MAIL_USER");
            }
            String subject = "CHÀO MỪNG TỚI HỆ THỐNG JAVAMAIL ";
            String body = "Kinh gui " + firstName + ",\n\n"
                    + "Cảm ơn vì đã tham gia vào email\n\n"
                    + "Chúc " + firstName + " ngày mới vui vui\n\n"
                    + "Tất Đô";
            boolean isBodyHTML = false;

            try {
                MailUtilGmail.sendMail(to, from, subject, body, isBodyHTML);
            } catch (MessagingException e) {
                String errorMessage
                        = "ERROR: Unable to send email. "
                        + "Check Tomcat logs for details.<br>"
                        + "ERROR MESSAGE: " + e.getMessage();
                request.setAttribute("errorMessage", errorMessage);

                this.log(
                        "Unable to send email.\n"
                        + "TO: " + email + "\n"
                        + "FROM: " + from + "\n"
                        + "SUBJECT: " + subject + "\n\n"
                        + body + "\n\n"
                        + e.toString());
            }

            url = "/thanks.jsp";
        }}

        getServletContext()
                .getRequestDispatcher(url)
                .forward(request, response);
    }

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {
        doPost(request, response);
    }
}