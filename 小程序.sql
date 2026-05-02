-- 创建数据库
CREATE DATABASE IF NOT EXISTS interview_questions DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE interview_questions;

-- 创建面试题分类表
CREATE TABLE IF NOT EXISTS category (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL COMMENT '分类名称',
    description VARCHAR(200) COMMENT '分类描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='面试题分类表';

-- 创建面试题表
CREATE TABLE IF NOT EXISTS question (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    category_id BIGINT NOT NULL COMMENT '所属分类ID',
    title VARCHAR(200) NOT NULL COMMENT '问题标题',
    content TEXT COMMENT '问题内容',
    difficulty TINYINT DEFAULT 1 COMMENT '难度等级(1-简单, 2-中等, 3-困难)',
    question_type VARCHAR(20) NOT NULL DEFAULT 'essay' COMMENT 'choice/essay',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    favorite_count INT DEFAULT 0 COMMENT '收藏次数',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (category_id) REFERENCES category(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='面试题表';

-- 创建答案表
CREATE TABLE IF NOT EXISTS answer (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    question_id BIGINT NOT NULL COMMENT '所属问题ID',
    content TEXT NOT NULL COMMENT '答案内容',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (question_id) REFERENCES question(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='答案表';

-- 创建用户表
CREATE TABLE IF NOT EXISTS user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    openid VARCHAR(100) NOT NULL UNIQUE COMMENT '微信openid',
    nick_name VARCHAR(50) COMMENT '用户昵称',
    avatar_url VARCHAR(200) COMMENT '用户头像',
    gender TINYINT COMMENT '性别(0-未知, 1-男, 2-女)',
    role VARCHAR(20) DEFAULT 'USER' COMMENT '用户角色(USER-普通用户, ADMIN-管理员)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 创建收藏表
CREATE TABLE IF NOT EXISTS favorite (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    question_id BIGINT NOT NULL COMMENT '问题ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
    UNIQUE KEY uk_user_question (user_id, question_id),
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE,
    FOREIGN KEY (question_id) REFERENCES question(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='收藏表';

-- 插入分类数据
INSERT INTO category (name, description) VALUES
('Java基础', 'Java语言核心基础知识'),
('集合框架', 'Java集合框架相关知识'),
('多线程', 'Java多线程编程相关知识'),
('Spring框架', 'Spring框架相关知识'),
('数据库', 'MySQL、Oracle等数据库相关知识');

-- 插入面试题数据
INSERT INTO question (category_id, title, content, difficulty) VALUES
(1, '什么是Java的跨平台性？', 'Java的跨平台性是指什么？它是如何实现的？', 1),
(1, 'Java中的基本数据类型有哪些？', 'Java中的基本数据类型包括哪些？它们的大小分别是多少？', 1),
(2, 'ArrayList和LinkedList的区别是什么？', 'ArrayList和LinkedList在实现原理、性能特点等方面有哪些区别？', 2),
(2, 'HashMap的实现原理是什么？', 'HashMap的底层数据结构是什么？它是如何处理哈希冲突的？', 3),
(3, '什么是线程安全？如何实现线程安全？', '线程安全的概念是什么？Java中有哪些实现线程安全的方式？', 2),
(3, 'synchronized和volatile的区别是什么？', 'synchronized和volatile关键字在实现线程安全方面有哪些不同？', 3),
(4, 'Spring中的IOC是什么？它的作用是什么？', 'Spring框架中的控制反转(IOC)是什么？它有什么作用？', 2),
(4, 'Spring AOP的实现原理是什么？', 'Spring的面向切面编程(AOP)是如何实现的？有哪些核心概念？', 3),
(5, '什么是事务？事务的ACID特性是什么？', '数据库事务的概念是什么？ACID特性分别指什么？', 2),
(5, 'MySQL中的索引有哪些类型？B+树索引的特点是什么？', 'MySQL支持哪些索引类型？B+树索引的结构和特点是什么？', 3);

-- 插入答案数据
INSERT INTO answer (question_id, content) VALUES
(1, 'Java的跨平台性是指Java程序可以在不同的操作系统上运行，而不需要修改代码。它是通过Java虚拟机(JVM)实现的，Java源代码编译成字节码，然后由不同平台的JVM解释执行。'),
(2, 'Java中的基本数据类型包括：byte(1字节)、short(2字节)、int(4字节)、long(8字节)、float(4字节)、double(8字节)、char(2字节)、boolean(1位)。'),
(3, 'ArrayList基于动态数组实现，查询快(时间复杂度O(1))，增删慢(时间复杂度O(n))；LinkedList基于双向链表实现，查询慢(时间复杂度O(n))，增删快(时间复杂度O(1))。'),
(4, 'HashMap在JDK1.8及以后的版本中采用数组+链表+红黑树的结构实现。当哈希冲突发生时，首先以链表形式存储，当链表长度超过阈值(8)且数组容量足够大(>=64)时，会转换为红黑树。'),
(5, '线程安全是指多个线程同时访问共享资源时，不会导致数据不一致或其他意外情况。实现方式包括：使用synchronized关键字、使用volatile关键字、使用Lock接口的实现类、使用原子类等。'),
(6, 'synchronized是一种锁机制，可以保证原子性、可见性和有序性；volatile只能保证可见性和有序性，不能保证原子性。synchronized是重量级锁，volatile是轻量级的。'),
(7, 'IOC(控制反转)是Spring的核心思想之一，它将对象的创建和依赖关系的管理交给Spring容器来完成，而不是由开发者手动创建。这样可以降低代码的耦合度，提高代码的可维护性。'),
(8, 'Spring AOP基于动态代理实现，主要有两种方式：JDK动态代理(基于接口)和CGLIB动态代理(基于类)。核心概念包括：切面(Aspect)、连接点(Join Point)、通知(Advice)、切入点(Pointcut)、目标对象(Target)等。'),
(9, '事务是数据库操作的一个执行单元，要么全部成功，要么全部失败。ACID特性包括：原子性(Atomicity)、一致性(Consistency)、隔离性(Isolation)、持久性(Durability)。'),
(10, 'MySQL中的索引类型包括：B+树索引、哈希索引、全文索引等。B+树索引的特点是：叶子节点存储数据，非叶子节点存储索引；所有叶子节点通过指针连接，便于范围查询；查询效率稳定，时间复杂度为O(log n)。');

-- 插入用户数据
INSERT INTO user (openid, nick_name, avatar_url, gender, role) VALUES
('openid1234567890', 'Java程序员小王', 'https://example.com/avatar1.jpg', 1, 'USER'),
('openid0987654321', 'Java开发工程师小李', 'https://example.com/avatar2.jpg', 1, 'USER'),
('openid1357924680', 'Java架构师小张', 'https://example.com/avatar3.jpg', 1, 'ADMIN');

-- 插入收藏数据
INSERT INTO favorite (user_id, question_id) VALUES
(1, 1),
(1, 3),
(2, 2),
(2, 4),
(3, 5),
(3, 7);

-- 创建视图：问题和答案的关联视图
CREATE OR REPLACE VIEW question_answer_view AS
SELECT 
    q.id as question_id,
    q.category_id,
    c.name as category_name,
    q.title,
    q.content as question_content,
    q.difficulty,
    q.view_count,
    q.favorite_count,
    a.content as answer_content,
    q.create_time
FROM 
    question q
JOIN 
    category c ON q.category_id = c.id
JOIN 
    answer a ON q.id = a.question_id;
