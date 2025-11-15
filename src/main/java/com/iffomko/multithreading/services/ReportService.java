package com.iffomko.multithreading.services;

import com.iffomko.multithreading.domain.Book;
import com.iffomko.multithreading.domain.Report;
import com.iffomko.multithreading.domain.ReportStatus;
import com.iffomko.multithreading.repositories.BookRepository;
import com.iffomko.multithreading.repositories.ReportRepository;
import com.iffomko.multithreading.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
public class ReportService {

    private final ReportRepository reportRepository;
    private final UserRepository userRepository;
    private final BookRepository bookRepository;

    @Autowired
    public ReportService(ReportRepository reportRepository, UserRepository userRepository, BookRepository bookRepository) {
        this.reportRepository = reportRepository;
        this.userRepository = userRepository;
        this.bookRepository = bookRepository;
    }

    public Report getReportById(Long id) {
        return reportRepository.findById(id).orElse(null);
    }

    public Long createReport() {
        Report report = new Report(ReportStatus.CREATED, null);
        Report savedReport = reportRepository.save(report);
        return savedReport.getId();
    }

    @Async
    public CompletableFuture<Void> generateReportAsync(Long reportId) {
        return CompletableFuture.runAsync(() -> {
            try {
                long startTotalTime = System.currentTimeMillis();

                long startTime = System.currentTimeMillis();
                long userCount = userRepository.count();
                Thread.sleep(100);
                long elapsed = (System.currentTimeMillis() - startTime);
                String usersReport = generateUsersHtml(userCount, elapsed);

                startTime = System.currentTimeMillis();
                List<Book> books = bookRepository.findAll();
                Thread.sleep(150);
                elapsed = (System.currentTimeMillis() - startTime);
                String booksReport = generateBooksHtml(books, elapsed);

                long totalElapsed = (System.currentTimeMillis() - startTotalTime);

                String fullHtml = generateFullHtml(booksReport, booksReport, totalElapsed);

                Report report = reportRepository.findById(reportId).orElseThrow();
                report.setContent(fullHtml);
                report.setStatus(ReportStatus.COMPLETED);
                reportRepository.save(report);

            } catch (Exception e) {
                Report report = reportRepository.findById(reportId).orElseThrow();
                report.setStatus(ReportStatus.ERROR);
                reportRepository.save(report);
            }
        });
    }

    private String generateUsersHtml(long userCount, long elapsedTime) {
        return "<h2>Статистика пользователей</h2>" +
                "<p>Количество зарегистрированных пользователей: " + userCount + "</p>" +
                "<p>Время вычисления: " + elapsedTime + " мс</p>";
    }

    private String generateBooksHtml(List<Book> books, long elapsedTime) {
        StringBuilder html = new StringBuilder();
        html.append("<h2>Список книг</h2>");
        html.append("<table border='1' style='border-collapse: collapse; width: 100%;'>");
        html.append("<tr><th>ID</th><th>Название</th><th>Автор</th><th>ISBN</th><th>Год издания</th><th>Владелец</th></tr>");

        for (Book book : books) {
            html.append("<tr>")
                    .append("<td>").append(book.getId()).append("</td>")
                    .append("<td>").append(book.getTitle()).append("</td>")
                    .append("<td>").append(book.getAuthor()).append("</td>")
                    .append("<td>").append(book.getIsbn()).append("</td>")
                    .append("<td>").append(book.getPublicationYear()).append("</td>")
                    .append("<td>").append(book.getUser() != null ? book.getUser().getUsername() : "Нет").append("</td>")
                    .append("</tr>");
        }

        html.append("</table>");
        html.append("<p>Время вычисления: ").append(elapsedTime).append(" мс</p>");

        return html.toString();
    }

    private String generateFullHtml(String usersHtml, String booksHtml, long totalElapsed) {
        return "<!DOCTYPE html>" +
                "<html>" +
                "<head>" +
                "<meta charset='UTF-8'>" +
                "<title>Отчет приложения</title>" +
                "<style>" +
                "body { font-family: Arial, sans-serif; margin: 20px; }" +
                "h1 { color: #333; }" +
                "table { margin: 20px 0; }" +
                "th, td { padding: 8px; text-align: left; border: 1px solid #ddd; }" +
                "th { background-color: #f2f2f2; }" +
                "</style>" +
                "</head>" +
                "<body>" +
                "<h1>Отчет приложения</h1>" +
                usersHtml +
                booksHtml +
                "<h2>Общее время формирования отчета</h2>" +
                "<p>Общее время: " + totalElapsed + " мс</p>" +
                "</body>" +
                "</html>";
    }
}
