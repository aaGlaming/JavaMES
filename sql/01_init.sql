-- 首次执行。表已存在时不必再跑。

CREATE TABLE IF NOT EXISTS work_center (
  id BIGINT NOT NULL AUTO_INCREMENT,
  code VARCHAR(32) NOT NULL,
  name VARCHAR(64) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_work_center_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS work_order (
  id BIGINT NOT NULL AUTO_INCREMENT,
  code VARCHAR(32) NOT NULL,
  process_hours DECIMAL(10,2) NOT NULL,
  due_hour DECIMAL(10,2) NOT NULL,
  weight INT NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_work_order_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS schedule_plan (
  id BIGINT NOT NULL AUTO_INCREMENT,
  source VARCHAR(16) NOT NULL,
  sequence_text VARCHAR(255) NOT NULL,
  weighted_tardiness DECIMAL(10,2) NOT NULL,
  makespan_hours DECIMAL(10,2) NOT NULL,
  agent_weighted_tardiness DECIMAL(10,2) NULL,
  score_mismatch TINYINT(1) NOT NULL DEFAULT 0,
  degraded TINYINT(1) NOT NULL DEFAULT 0,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS schedule_operation (
  id BIGINT NOT NULL AUTO_INCREMENT,
  plan_id BIGINT NOT NULL,
  order_id BIGINT NOT NULL,
  order_code VARCHAR(32) NOT NULL,
  machine_id BIGINT NOT NULL,
  machine_code VARCHAR(32) NOT NULL,
  start_hour DECIMAL(10,2) NOT NULL,
  end_hour DECIMAL(10,2) NOT NULL,
  seq_no INT NOT NULL,
  PRIMARY KEY (id),
  KEY idx_operation_plan (plan_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS agent_run (
  id BIGINT NOT NULL AUTO_INCREMENT,
  plan_id BIGINT NOT NULL,
  run_key VARCHAR(64) NOT NULL,
  agent_weighted_tardiness DECIMAL(10,2) NULL,
  degraded TINYINT(1) NOT NULL DEFAULT 0,
  proposal_sequence VARCHAR(255) NOT NULL,
  PRIMARY KEY (id),
  KEY idx_agent_run_plan (plan_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS agent_tool_call (
  id BIGINT NOT NULL AUTO_INCREMENT,
  run_id BIGINT NOT NULL,
  call_order INT NOT NULL,
  tool_name VARCHAR(64) NOT NULL,
  arguments_json VARCHAR(2000) NOT NULL,
  result_summary VARCHAR(500) NOT NULL,
  PRIMARY KEY (id),
  KEY idx_tool_call_run (run_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
