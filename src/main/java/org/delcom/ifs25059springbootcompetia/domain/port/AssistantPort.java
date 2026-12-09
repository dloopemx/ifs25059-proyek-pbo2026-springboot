package org.delcom.ifs25059springbootcompetia.domain.port;

import java.util.Map;

public interface AssistantPort {
    Map<String, String> reply(String message);
}
