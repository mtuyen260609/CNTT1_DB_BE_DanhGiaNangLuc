-- I1. Phim chính kịch, hài dài từ 100 phút (xem đề). Viết MỘT câu SELECT bên dưới, kết thúc bằng dấu ;
SELECT title, gender, duration_min
FROM movie
WHERE genre IN ('DRAMA', 'COMEDY') AND duration_min >= 100
ORDER BY duration_min DESC, title ASC;
