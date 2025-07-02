CREATE TABLE users (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(50) NOT NULL UNIQUE,
  password VARCHAR(100) NOT NULL,
  role VARCHAR(20) NOT NULL DEFAULT 'USER',
  no VARCHAR(50),
  name VARCHAR(100),
  email VARCHAR(100),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE courseware (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  subject VARCHAR(100) NOT NULL,
  title VARCHAR(255) NOT NULL,
  type ENUM('ppt', 'pdf', 'video', 'exercise') NOT NULL,
  file_url TEXT NOT NULL,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  teacher_id BIGINT NOT NULL,
  FOREIGN KEY (teacher_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE resource_download_log (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  resource_id BIGINT NOT NULL,
  download_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  FOREIGN KEY (resource_id) REFERENCES courseware(id) ON DELETE CASCADE
);

CREATE TABLE user_log (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  role VARCHAR(20) NOT NULL,
  action_type ENUM('login', 'view', 'download', 'submit', 'edit') NOT NULL,
  target_module VARCHAR(100), -- 例如 '练习模块'、'课件模块'
  timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);


CREATE TABLE learning_stats (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  student_id BIGINT NOT NULL,
  subject VARCHAR(100) NOT NULL,
  correct_rate DECIMAL(5,2) CHECK (correct_rate >= 0 AND correct_rate <= 100),
  wrong_knowledge_point TEXT, -- 存储高频错误点（如 JSON 字符串）
  stat_time DATE NOT NULL,
  FOREIGN KEY (student_id) REFERENCES users(id) ON DELETE CASCADE
);
