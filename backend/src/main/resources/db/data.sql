USE research_management;

INSERT IGNORE INTO sys_user (username, password, real_name, role, department) VALUES
('researcher1', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36Kz2L1g6Db7GYIcKaMDL9a', '张三', 'RESEARCHER', '计算机学院'),
('researcher2', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36Kz2L1g6Db7GYIcKaMDL9a', '李四', 'RESEARCHER', '数学学院'),
('college_admin', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36Kz2L1g6Db7GYIcKaMDL9a', '王院长', 'COLLEGE_ADMIN', '计算机学院'),
('school_admin', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36Kz2L1g6Db7GYIcKaMDL9a', '赵处长', 'SCHOOL_ADMIN', '科研处'),
('finance1', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36Kz2L1g6Db7GYIcKaMDL9a', '钱会计', 'FINANCE', '财务处');

INSERT IGNORE INTO research_project (project_name, project_type, applicant_id, status, budget_total, description, create_time) VALUES
('基于大数据的科研管理平台研究', 'NATIONAL', 1, 'PENDING_COLLEGE', 500000.00, '研究大数据技术在科研管理中的应用', NOW()),
('人工智能在医学影像分析中的应用', 'NATIONAL', 1, 'APPROVED', 800000.00, '利用深度学习技术进行医学影像分析', NOW()),
('区块链技术在供应链金融中的创新', 'PROVINCIAL', 1, 'DRAFT', 300000.00, '探索区块链在供应链金融中的应用场景', NOW()),
('智慧校园安全管理系统研发', 'SCHOOL', 2, 'PENDING_SCHOOL', 200000.00, '基于物联网的校园安全管理系统', NOW()),
('新能源材料性能优化研究', 'HORIZONTAL', 2, 'APPROVED', 150000.00, '与新能源企业合作开展材料性能优化', NOW()),
('云计算环境下数据安全保护机制研究', 'NATIONAL', 1, 'DRAFT', 600000.00, '研究云环境中的数据安全保护技术', NOW()),
('基于边缘计算的工业物联网平台', 'PROVINCIAL', 2, 'PENDING_COLLEGE', 350000.00, '构建边缘计算支持的工业物联网平台', NOW()),
('面向智慧城市的交通流量预测系统', 'SCHOOL', 1, 'REJECTED', 100000.00, '利用机器学习预测城市交通流量', NOW());
