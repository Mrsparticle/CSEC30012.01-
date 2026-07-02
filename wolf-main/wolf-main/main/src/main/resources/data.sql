INSERT IGNORE INTO t_user (user_id, username, password_hash, nickname, role_type, account_status)
VALUES (1, 'admin', '$2a$10$aZTCdCspjtfsoYw3c/BhsOtQ.fa3WeuNAXuyDgHo.aLh/94T9cT46', '系统管理员', 'ADMIN', 'ENABLED');

INSERT IGNORE INTO t_role_template (template_id, template_name, player_count, role_config_json, created_by, is_public)
VALUES
(1, '9人标准局', 9, JSON_ARRAY(
    JSON_OBJECT('roleName','狼人','campName','狼人阵营','count',3,'description','夜晚共同击杀一名玩家'),
    JSON_OBJECT('roleName','预言家','campName','好人阵营','count',1,'description','夜晚查验一名玩家阵营'),
    JSON_OBJECT('roleName','女巫','campName','好人阵营','count',1,'description','拥有解药和毒药'),
    JSON_OBJECT('roleName','猎人','campName','好人阵营','count',1,'description','出局时可以带走一名玩家'),
    JSON_OBJECT('roleName','村民','campName','好人阵营','count',3,'description','通过发言和投票找出狼人')
), 1, 1),
(2, '6人新手局', 6, JSON_ARRAY(
    JSON_OBJECT('roleName','狼人','campName','狼人阵营','count',2,'description','夜晚共同击杀一名玩家'),
    JSON_OBJECT('roleName','预言家','campName','好人阵营','count',1,'description','夜晚查验一名玩家阵营'),
    JSON_OBJECT('roleName','村民','campName','好人阵营','count',3,'description','通过发言和投票找出狼人')
), 1, 1),
(3, '12人进阶局', 12, JSON_ARRAY(
    JSON_OBJECT('roleName','狼人','campName','狼人阵营','count',4,'description','夜晚共同击杀一名玩家'),
    JSON_OBJECT('roleName','预言家','campName','好人阵营','count',1,'description','夜晚查验一名玩家阵营'),
    JSON_OBJECT('roleName','女巫','campName','好人阵营','count',1,'description','拥有解药和毒药'),
    JSON_OBJECT('roleName','猎人','campName','好人阵营','count',1,'description','出局时可以带走一名玩家'),
    JSON_OBJECT('roleName','守卫','campName','好人阵营','count',1,'description','夜晚守护一名玩家'),
    JSON_OBJECT('roleName','村民','campName','好人阵营','count',4,'description','通过发言和投票找出狼人')
), 1, 1);
