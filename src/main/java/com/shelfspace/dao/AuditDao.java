package com.shelfspace.dao;

import com.shelfspace.model.AuditLog;
import java.util.List;

public interface AuditDao {
    int insert(AuditLog log);
    List<AuditLog> findRecent(int limit);
}
