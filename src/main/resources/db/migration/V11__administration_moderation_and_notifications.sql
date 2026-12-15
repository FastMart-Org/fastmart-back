CREATE TABLE audit_logs (
 id UUID PRIMARY KEY,
 actor_user_id UUID REFERENCES users(id),
 action VARCHAR(100) NOT NULL,
 resource_type VARCHAR(60) NOT NULL,
 resource_id UUID,
 occurred_at TIMESTAMP WITH TIME ZONE NOT NULL,
 details TEXT
);
CREATE INDEX ix_audit_logs_time ON audit_logs(occurred_at DESC);
CREATE INDEX ix_audit_logs_resource ON audit_logs(resource_type,resource_id,occurred_at DESC);

CREATE TABLE content_reports (
 id UUID PRIMARY KEY,
 reporter_user_id UUID NOT NULL REFERENCES users(id),
 resource_type VARCHAR(60) NOT NULL,
 resource_id UUID NOT NULL,
 reason VARCHAR(2000) NOT NULL,
 status VARCHAR(24) NOT NULL,
 reviewer_user_id UUID REFERENCES users(id),
 resolution VARCHAR(2000),
 created_at TIMESTAMP WITH TIME ZONE NOT NULL,
 reviewed_at TIMESTAMP WITH TIME ZONE,
 CONSTRAINT ck_content_report_status CHECK (status IN ('OPEN','REVIEWED','DISMISSED'))
);
CREATE INDEX ix_content_reports_queue ON content_reports(status,created_at);
CREATE INDEX ix_content_reports_resource ON content_reports(resource_type,resource_id,status);

CREATE TABLE user_notifications (
 id UUID PRIMARY KEY,
 user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
 type VARCHAR(80) NOT NULL,
 title VARCHAR(180) NOT NULL,
 message VARCHAR(2000) NOT NULL,
 metadata TEXT,
 read_at TIMESTAMP WITH TIME ZONE,
 created_at TIMESTAMP WITH TIME ZONE NOT NULL
);
CREATE INDEX ix_notifications_user ON user_notifications(user_id,created_at DESC);
