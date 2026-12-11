-- CineBook sample data. Run AFTER schema.sql (or after the backend has created the tables).
-- Admin user, theatres, screens, seats and shows are created automatically by the backend DataSeeder.

USE cinebook;

INSERT IGNORE INTO roles (name) VALUES ('ROLE_USER'), ('ROLE_ADMIN');

INSERT IGNORE INTO coupons (code, description, discount_percent, max_discount, min_amount, valid_till, active) VALUES
('WELCOME50','50% off on your first booking',50,150,200,'2030-12-31',1),
('MOVIE20','20% off on any booking',20,100,300,'2030-12-31',1),
('WEEKEND10','10% off all weekend',10,80,0,'2030-12-31',1);

INSERT INTO movies (title, genre, language, duration_mins, rating, status, release_date, cast_members, director, description, created_at) VALUES
('Midnight Protocol','Action,Thriller','English',138,8.1,'NOW_SHOWING','2026-11-20','Ethan Cross, Mira Voss, Daniel Okoye','Rhea Malhotra','A burned-out intelligence analyst has one night to stop a cyber-heist that could black out an entire city.',NOW()),
('Monsoon Letters','Romance,Drama','Hindi',142,7.9,'NOW_SHOWING','2026-11-27','Aarav Kapoor, Naina Sethi','Kabir Anand','Two strangers exchange handwritten letters through one rainy season in Mumbai and slowly fall for the voice behind the words.',NOW()),
('Kaaval','Action,Crime','Tamil',155,8.3,'NOW_SHOWING','2026-11-13','Vikram Selvan, Anjali Devi','Mohan Raj','An honest inspector takes on a powerful smuggling syndicate in a coastal town where everyone owes someone a favour.',NOW()),
('The Last Orbit','Sci-Fi,Adventure','English',149,8.4,'NOW_SHOWING','2026-11-06','Lena Hart, Marcus Bell, Yuki Tanaka','Oliver Grant','When their station loses contact with Earth, a crew of five must travel through a debris field to bring humanity''s last message home.',NOW()),
('Mane Habba','Family,Comedy','Kannada',128,7.6,'NOW_SHOWING','2026-11-28','Dhruva Gowda, Meghana Rao','Suresh Hegde','A big joint family gathers for one chaotic wedding in Mysuru where every secret comes out before the muhurtham.',NOW()),
('Shadow Lane','Horror,Mystery','Telugu',121,7.2,'NOW_SHOWING','2026-12-04','Priya Varma, Karthik Reddy','Naveen Chandra','A group of friends renting a heritage house in Hyderabad discover why its last tenants never left.',NOW()),
('Laugh Riot','Comedy','Hindi',132,7.0,'NOW_SHOWING','2026-11-21','Rohan Mehra, Simran Bedi, Pankaj Tiwari','Anil Deshmukh','Three failed stand-up comedians accidentally become bodyguards for a very nervous politician.',NOW()),
('Paper Kingdoms','Animation,Family,Adventure','English',104,8.0,'NOW_SHOWING','2026-11-25','Voices of Ella Brooks, Sam Rivera','Chloe Winters','A girl folds a paper boat that sails into a hidden world where origami kingdoms are at war.',NOW()),
('Iron Verdict','Drama,Crime,Thriller','Hindi',160,8.5,'NOW_SHOWING','2026-10-30','Rajat Bhargava, Tanvi Joshi, Irfan Qureshi','Siddharth Rao','A retired judge reopens the case that ended his career and uncovers who really controlled the courtroom.',NOW()),
('Neon Dynasty','Sci-Fi,Action','English',144,0.0,'UPCOMING','2026-12-25','Jade Moreno, Kenji Ito','Victor Hale','In a city ruled by rival corporations, a courier steals data that could topple every dynasty at once.',NOW()),
('Sandalwood Nights','Romance,Comedy','Kannada',136,0.0,'UPCOMING','2026-12-19','Yash Naik, Shruthi Bhat','Pavan Kumar','A film-set romance in Bengaluru gets complicated when the lead pair secretly can''t stand each other.',NOW()),
('Rudhra Veeran','Action,Drama','Telugu',165,0.0,'UPCOMING','2027-01-14','Teja Kumar, Lavanya Rao','S. Prasad','A village warrior returns to defend his land against a ruthless mining baron in this large-scale action drama.',NOW());
