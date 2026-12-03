package com.example.lab5_web.web;

import com.example.lab5_web.library.dao.BookCopyDao;
import com.example.lab5_web.library.dao.BookDao;
import com.example.lab5_web.library.dao.LoanDao;
import com.example.lab5_web.library.dao.LookupDao;
import com.example.lab5_web.library.dao.ReaderDao;
import com.example.lab5_web.library.dao.UserDao;
import com.example.lab5_web.library.entity.UserRole;
import com.example.lab5_web.web.security.SessionUser;
import com.example.lab5_web.library.exception.LibraryException;
import com.example.lab5_web.web.command.Command;
import com.example.lab5_web.web.command.ViewResult;
import com.example.lab5_web.web.command.admin.AddBookCommand;
import com.example.lab5_web.web.command.admin.AddBookFormCommand;
import com.example.lab5_web.web.command.admin.AddCopyCommand;
import com.example.lab5_web.web.command.admin.AddCopyFormCommand;
import com.example.lab5_web.web.command.admin.WriteOffCommand;
import com.example.lab5_web.web.command.admin.WriteOffFormCommand;
import com.example.lab5_web.web.command.guest.ErrorCommand;
import com.example.lab5_web.web.command.guest.FindBooksCommand;
import com.example.lab5_web.web.command.guest.ForbiddenCommand;
import com.example.lab5_web.web.command.guest.FreeCopiesCommand;
import com.example.lab5_web.web.command.guest.HomeCommand;
import com.example.lab5_web.web.command.guest.LoginCommand;
import com.example.lab5_web.web.command.guest.LoginFormCommand;
import com.example.lab5_web.web.command.guest.LogoutCommand;
import com.example.lab5_web.web.command.guest.RegisterCommand;
import com.example.lab5_web.web.command.guest.RegisterFormCommand;
import com.example.lab5_web.web.command.user.AddReaderCommand;
import com.example.lab5_web.web.command.user.AddReaderFormCommand;
import com.example.lab5_web.web.command.user.DebtorsCommand;
import com.example.lab5_web.web.command.user.IssueCommand;
import com.example.lab5_web.web.command.user.IssueFormCommand;
import com.example.lab5_web.web.command.user.ReturnCommand;
import com.example.lab5_web.web.command.user.ReturnFormCommand;
import com.example.lab5_web.web.security.AccessPolicy;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class FrontController extends HttpServlet {
  private static final Logger log = LoggerFactory.getLogger(FrontController.class);

  private static final String GENERIC_ERROR = "Произошла внутренняя ошибка. Попробуйте повторить попытку позже.";

  private final Map<String, Command> commands = new HashMap<>();
  private TemplateRenderer renderer;

  @Override
  public void init() throws ServletException {
    BookDao bookDao = new BookDao();
    BookCopyDao bookCopyDao = new BookCopyDao();
    LoanDao loanDao = new LoanDao();
    ReaderDao readerDao = new ReaderDao();
    LookupDao lookupDao = new LookupDao();
    UserDao userDao = new UserDao();

    // --- GUEST: доступно без входа в систему (пакет command.guest) ---
    commands.put("GET /", new HomeCommand());
    commands.put("GET /login", new LoginFormCommand());
    commands.put("POST /login", new LoginCommand(userDao));
    commands.put("GET /register", new RegisterFormCommand());
    commands.put("POST /register", new RegisterCommand(userDao));
    commands.put("POST /logout", new LogoutCommand());
    commands.put("GET /403", new ForbiddenCommand());
    commands.put("GET /books", new FindBooksCommand(bookDao, lookupDao));
    commands.put("GET /copies", new FreeCopiesCommand(bookDao, lookupDao));
    commands.put("GET /error", new ErrorCommand());

    // --- USER и ADMIN: выдача, возврат, должники, читатель (пакет command.user) ---
    commands.put("GET /issue", new IssueFormCommand(lookupDao, userDao));
    commands.put("POST /issue", new IssueCommand(loanDao, lookupDao, userDao));
    commands.put("GET /return", new ReturnFormCommand(lookupDao));
    commands.put("POST /return", new ReturnCommand(loanDao, lookupDao));
    commands.put("GET /debtors", new DebtorsCommand(readerDao));
    commands.put("GET /addreader", new AddReaderFormCommand(userDao, lookupDao));
    commands.put("POST /addreader", new AddReaderCommand(readerDao));

    // --- только ADMIN: списание, добавление книг и экземпляров (пакет command.admin) ---
    commands.put("GET /writeoff", new WriteOffFormCommand(lookupDao));
    commands.put("POST /writeoff", new WriteOffCommand(bookCopyDao, lookupDao));
    commands.put("GET /addbook", new AddBookFormCommand(lookupDao));
    commands.put("POST /addbook", new AddBookCommand(bookDao));
    commands.put("GET /addcopy", new AddCopyFormCommand(lookupDao));
    commands.put("POST /addcopy", new AddCopyCommand(bookCopyDao));

    // маршрут без записи в AccessPolicy фильтры считают защищённым (USER) - предупредим об этом при запуске
    commands.keySet().forEach(key -> {
      String routePath = key.substring(key.indexOf(' ') + 1);
      if (!AccessPolicy.isKnownRoute(routePath)) {
        log.warn("Маршрут {} не описан в AccessPolicy, по умолчанию он требует роль USER", key);
      }
    });

    renderer = new TemplateRenderer(getServletContext());
    log.info("Диспетчер инициализирован, зарегистрировано маршрутов: {}", commands.size());
  }

  @Override
  protected void service(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {
    boolean errorDispatch = request.getDispatcherType() == DispatcherType.ERROR;
    String path = resolvePath(request);

    // каждому пользователю соответствует объект сессии; cookie обновляются до отправки ответа
    HttpSession session = request.getSession(true);
    if (!errorDispatch) {
      VisitTracker.track(request, response, session);
    }

    String method = errorDispatch ? "GET" : request.getMethod();
    String key = method + " " + path;
    log.info("Запрос: {} от {}", key, request.getRemoteAddr());

    Command command = commands.get(key);
    if (command == null) {
      boolean pathKnown = commands.containsKey("GET " + path) || commands.containsKey("POST " + path);
      log.warn("Маршрут не найден: {}", key);
      showError(request, response, session,
          pathKnown ? HttpServletResponse.SC_METHOD_NOT_ALLOWED : HttpServletResponse.SC_NOT_FOUND,
          pathKnown ? "Эта операция недоступна для данного адреса." : "Страница не найдена.");
      return;
    }

    try {
      ViewResult result = command.execute(request);
      if (result.isRedirect()) {
        log.debug("Перенаправление на {}", result.getRedirect());
        response.sendRedirect(request.getContextPath() + result.getRedirect());
      } else {
        Map<String, Object> model = new HashMap<>(result.getModel());
        addCommonData(session, model);
        renderer.render(request, response, result.getView(), model);
      }
    } catch (LibraryException e) {
      log.error("Ошибка [{}] при обработке {}: {}", e.getErrorCode(), key, e.getMessage(), e);
      int status = e.getErrorCode() == LibraryException.ErrorCode.DB_UNAVAILABLE
          ? HttpServletResponse.SC_SERVICE_UNAVAILABLE
          : HttpServletResponse.SC_INTERNAL_SERVER_ERROR;
      fail(request, response, session, status, e.getUserMessage());
    } catch (Exception e) {
      log.error("Непредвиденная ошибка при обработке {}", key, e);
      fail(request, response, session, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, GENERIC_ERROR);
    }
  }

  private String resolvePath(HttpServletRequest request) {
    String path = request.getServletPath();
    String info = request.getPathInfo();
    if (info != null) {
      path += info;
    }
    if (path.isEmpty()) {
      path = "/";
    }
    if (path.length() > 1 && path.endsWith("/")) {
      path = path.substring(0, path.length() - 1);
    }
    return path;
  }

  private void fail(HttpServletRequest request, HttpServletResponse response,
                    HttpSession session, int status, String message) throws IOException {
    if (response.isCommitted()) {
      log.warn("Ответ уже отправлен, страницу ошибки показать нельзя");
      return;
    }
    response.resetBuffer();
    showError(request, response, session, status, message);
  }

  private void showError(HttpServletRequest request, HttpServletResponse response,
                         HttpSession session, int status, String message) throws IOException {
    response.setStatus(status);
    Map<String, Object> model = new HashMap<>();
    model.put("status", status);
    model.put("message", message);
    addCommonData(session, model);
    renderer.render(request, response, "error", model);
  }

  private void addCommonData(HttpSession session, Map<String, Object> model) {
    Flash.moveToModel(session, model);
    VisitTracker.moveToModel(session, model);

    Object value = session.getAttribute(SessionUser.SESSION_ATTRIBUTE);
    SessionUser currentUser = value instanceof SessionUser user ? user : null;
    model.put("currentUser", currentUser);
    model.put("canIssue", currentUser != null
        && (currentUser.getRole() == UserRole.USER || currentUser.getRole() == UserRole.ADMIN));
    model.put("isAdmin", currentUser != null && currentUser.getRole() == UserRole.ADMIN);
  }

  @Override
  public void destroy() {
    log.info("Диспетчер остановлен");
  }
}
