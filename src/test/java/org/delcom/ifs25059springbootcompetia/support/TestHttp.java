package org.delcom.ifs25059springbootcompetia.support;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Minimal in-memory servlet session/request doubles for controller unit tests (no servlet container needed). */
public final class TestHttp {
    private TestHttp() { }

    /** A session state holder; {@link #asSession()} exposes it as {@link HttpSession}. */
    public static final class FakeSession {
        private final Map<String, Object> attributes = new HashMap<>();
        private String id = UUID.randomUUID().toString();
        private boolean invalidated;

        public HttpSession asSession() {
            return (HttpSession) Proxy.newProxyInstance(HttpSession.class.getClassLoader(), new Class<?>[] {HttpSession.class},
                    (proxy, method, args) -> switch (method.getName()) {
                        case "getAttribute" -> attributes.get((String) args[0]);
                        case "setAttribute" -> { attributes.put((String) args[0], args[1]); yield null; }
                        case "removeAttribute" -> { attributes.remove((String) args[0]); yield null; }
                        case "invalidate" -> { invalidated = true; attributes.clear(); yield null; }
                        case "getId" -> id;
                        case "hashCode" -> System.identityHashCode(proxy);
                        case "equals" -> proxy == args[0];
                        case "toString" -> "FakeSession[" + id + "]";
                        default -> throw new UnsupportedOperationException(method.getName());
                    });
        }

        public boolean isInvalidated() { return invalidated; }
        public String getId() { return id; }
        public Object get(String key) { return attributes.get(key); }
    }

    /** A request holder; {@link #asRequest()} exposes it as {@link HttpServletRequest}. */
    public static final class FakeRequest {
        private final Map<String, String> parameters = new HashMap<>();
        private String requestMethod = "GET";
        private String uri = "/";
        private FakeSession session;
        private HttpSession sessionView;

        public FakeRequest parameter(String name, String value) { parameters.put(name, value); return this; }
        public FakeRequest call(String httpMethod, String requestUri) { requestMethod = httpMethod; uri = requestUri; return this; }
        public FakeSession session() { return session; }
        public HttpSession httpSession() { return sessionView; }

        public HttpServletRequest asRequest() {
            return (HttpServletRequest) Proxy.newProxyInstance(HttpServletRequest.class.getClassLoader(),
                    new Class<?>[] {HttpServletRequest.class}, (proxy, method, args) -> switch (method.getName()) {
                        case "getParameter" -> parameters.get((String) args[0]);
                        case "getMethod" -> requestMethod;
                        case "getRequestURI" -> uri;
                        case "getContextPath" -> "";
                        case "getSession" -> {
                            boolean create = args == null || (Boolean) args[0];
                            if ((session == null || session.isInvalidated()) && create) {
                                session = new FakeSession();
                                sessionView = session.asSession();
                            }
                            yield session == null || session.isInvalidated() ? null : sessionView;
                        }
                        case "changeSessionId" -> { session.id = UUID.randomUUID().toString(); yield session.id; }
                        case "hashCode" -> System.identityHashCode(proxy);
                        case "equals" -> proxy == args[0];
                        case "toString" -> "FakeRequest";
                        default -> throw new UnsupportedOperationException(method.getName());
                    });
        }
    }

    /** A session that is already signed in as the given account id. */
    public static HttpSession signedIn(Long accountId) {
        FakeSession session = new FakeSession();
        HttpSession view = session.asSession();
        view.setAttribute("COMPETIA_ACCOUNT_ID", accountId);
        return view;
    }

    public static HttpSession anonymous() { return new FakeSession().asSession(); }
}
