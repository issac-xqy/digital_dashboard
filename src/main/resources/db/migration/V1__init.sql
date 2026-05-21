-- 1. 就业行业
CREATE TABLE industry_data (
    id INT PRIMARY KEY AUTO_INCREMENT,
    category VARCHAR(50) NOT NULL,
    `value` INT NOT NULL
);

INSERT INTO industry_data (category, `value`) VALUES
('旅游行业', 100),
('金融行业', 200),
('游戏行业', 170),
('教育行业', 210),
('交通行业', 280),
('其他行业', 150);

-- 2. 人员变化
CREATE TABLE personnel_data (
    id INT PRIMARY KEY AUTO_INCREMENT,
    `month` VARCHAR(10) NOT NULL,
    fans INT NOT NULL,
    visitors INT NOT NULL
);

INSERT INTO personnel_data (`month`, fans, visitors) VALUES
('1月', 5, 10),
('2月', 20, 23),
('3月', 36, 38),
('4月', 10, 50),
('5月', 10, 20),
('6月', 20, 30),
('7月', 15, 45),
('8月', 40, 50),
('9月', 20, 30),
('10月', 20, 35),
('11月', 20, 40),
('12月', 20, 30);

-- 3. 年龄分布
CREATE TABLE age_distribution (
    id INT PRIMARY KEY AUTO_INCREMENT,
    age_range VARCHAR(20) NOT NULL,
    `value` INT NOT NULL
);

INSERT INTO age_distribution (age_range, `value`) VALUES
('20-29岁', 335),
('30-39岁', 310),
('40-49岁', 234),
('50-59岁', 170),
('60岁以上', 50);

-- 4. 技能掌握
CREATE TABLE skill_data (
    id INT PRIMARY KEY AUTO_INCREMENT,
    skill VARCHAR(50) NOT NULL,
    `value` INT NOT NULL
);

INSERT INTO skill_data (skill, `value`) VALUES
('HTML5', 80),
('CSS3', 76),
('JavaScript', 90),
('Vue', 85),
('MySQL', 89);

-- 5. 播放量
CREATE TABLE playback_data (
    id INT PRIMARY KEY AUTO_INCREMENT,
    `month` VARCHAR(10) NOT NULL,
    playbacks INT NOT NULL,
    shares INT NOT NULL
);

INSERT INTO playback_data (`month`, playbacks, shares) VALUES
('1月', 500, 130),
('2月', 200, 253),
('3月', 360, 328),
('4月', 100, 150),
('5月', 160, 250),
('6月', 270, 330),
('7月', 185, 145),
('8月', 140, 250),
('9月', 120, 530),
('10月', 320, 335),
('11月', 420, 240),
('12月', 520, 330);

-- 6. 地区分布
CREATE TABLE region_data (
    id INT PRIMARY KEY AUTO_INCREMENT,
    region VARCHAR(50) NOT NULL,
    `value` INT NOT NULL
);

INSERT INTO region_data (region, `value`) VALUES
('南昌', 335),
('九江', 310),
('新余', 200),
('赣州', 150),
('萍乡', 100),
('吉安', 50);

-- 7. 全国大学生人数分布（地图）
CREATE TABLE map_data (
    id INT PRIMARY KEY AUTO_INCREMENT,
    province VARCHAR(50) NOT NULL,
    `value` INT NOT NULL
);

INSERT INTO map_data (province, `value`) VALUES
('四川', 450),('北京', 500),('上海', 600),('天津', 400),('河北', 300),
('山西', 200),('内蒙古', 100),('辽宁', 200),('吉林', 300),('黑龙江', 400),
('江苏', 500),('浙江', 480),('安徽', 350),('福建', 320),('江西', 280),
('山东', 420),('河南', 380),('湖北', 360),('湖南', 340),('广东', 550),
('广西', 260),('重庆', 300),('贵州', 220),('云南', 240),('西藏', 50),
('陕西', 330),('甘肃', 180),('青海', 120),('宁夏', 100),('新疆', 200),
('台湾', 150),('香港', 80),('澳门', 30);
