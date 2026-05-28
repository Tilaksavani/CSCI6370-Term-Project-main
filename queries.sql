-- Query 1: Authenticate a user during login.
-- URL path: POST /login
-- Used by: UserService.authenticate()
SELECT user_id, username, email, password_hash
FROM users
WHERE username = ?;


-- Query 2: Register a new user with a BCrypt hashed password.
-- URL path: POST /register
-- Used by: UserService.registerUser()
INSERT INTO users (username, email, password_hash)
VALUES (?, ?, ?);


-- Query 3: Get the top 10 trending restaurants based on meal log count
-- in the past 7 days. Also computes each restaurant's average user rating.
-- URL path: GET /
-- Used by: RestaurantService.getTrendingRestaurants()
SELECT r.*, AVG(rv.rating) AS avg_user_rating, COUNT(ml.log_id) AS log_count
FROM restaurants r
JOIN menu_items mi ON r.restaurant_id = mi.restaurant_id
JOIN meal_logs ml ON mi.item_id = ml.item_id
LEFT JOIN reviews rv ON r.restaurant_id = rv.restaurant_id
WHERE ml.log_date >= DATE_SUB(CURDATE(), INTERVAL 7 DAY)
GROUP BY r.restaurant_id
ORDER BY log_count DESC
LIMIT 10;


-- Query 4: Browse all restaurants with optional price range and keyword filters.
-- URL path: GET /restaurants  (also ?priceRange=& and ?keyword=)
-- Used by: RestaurantService.getRestaurants()
SELECT r.*, AVG(rv.rating) AS avg_user_rating
FROM restaurants r
LEFT JOIN reviews rv ON r.restaurant_id = rv.restaurant_id
WHERE r.price_range = ?
  AND LOWER(r.categories) LIKE ?
GROUP BY r.restaurant_id
ORDER BY r.name ASC;


-- Query 5: Fetch a single restaurant by ID with its average user review rating.
-- URL path: GET /restaurants/{restaurantId}
-- Used by: RestaurantService.getRestaurantById()
SELECT r.*, AVG(rv.rating) AS avg_user_rating
FROM restaurants r
LEFT JOIN reviews rv ON r.restaurant_id = rv.restaurant_id
WHERE r.restaurant_id = ?
GROUP BY r.restaurant_id;


-- Query 6: Fetch the full menu for a restaurant ordered by section then name.
-- URL path: GET /restaurants/{restaurantId}
-- Used by: RestaurantService.getMenuItemsByRestaurant()
SELECT item_id, restaurant_id, menu_section, item_name, description, price
FROM menu_items
WHERE restaurant_id = ?
ORDER BY menu_section ASC, item_name ASC;


-- Query 7: Get the top 3 most-logged dishes for a restaurant.
-- URL path: GET /restaurants/{restaurantId}
-- Used by: RestaurantService.getTopDishesByRestaurant()
SELECT mi.*, COUNT(ml.log_id) AS log_count
FROM menu_items mi
JOIN meal_logs ml ON mi.item_id = ml.item_id
WHERE mi.restaurant_id = ?
GROUP BY mi.item_id
ORDER BY log_count DESC
LIMIT 3;


-- Query 8: Log a meal for the current user.
-- URL path: POST /logmeal
-- Used by: MealLogService.logMeal()
INSERT INTO meal_logs (user_id, item_id, log_date)
VALUES (?, ?, CURRENT_DATE);


-- Query 9: Fetch the full meal diary for the current user (3-table join).
-- URL path: GET /diary
-- Used by: MealLogService.getMealLogsByUser()
SELECT ml.log_id, ml.log_date, mi.item_name, mi.menu_section,
       mi.price, r.name AS restaurant_name, r.restaurant_id
FROM meal_logs ml
JOIN menu_items mi ON ml.item_id = mi.item_id
JOIN restaurants r ON mi.restaurant_id = r.restaurant_id
WHERE ml.user_id = ?
ORDER BY ml.log_date DESC, ml.log_id DESC;


-- Query 10: Delete a meal log entry.
-- URL path: POST /diary/delete
-- Used by: MealLogService.deleteMealLog()
DELETE FROM meal_logs
WHERE log_id = ?
  AND user_id = ?;


-- Query 11: Get aggregate stats for the current user (total meals and
-- unique restaurants visited).
-- URL path: GET /profile
-- Used by: MealLogService.getUserStats()
SELECT COUNT(*) AS total_meals,
       COUNT(DISTINCT mi.restaurant_id) AS unique_restaurants
FROM meal_logs ml
JOIN menu_items mi ON ml.item_id = mi.item_id
WHERE ml.user_id = ?;


-- Query 12: Fetch all reviews for a restaurant, newest first.
-- URL path: GET /restaurants/{restaurantId}
-- Used by: ReviewService.getReviewsByRestaurant()
SELECT rv.review_id, u.username, rv.rating, rv.review_text,
       rv.review_date, r.name AS restaurant_name, rv.restaurant_id
FROM reviews rv
JOIN users u ON rv.user_id = u.user_id
JOIN restaurants r ON rv.restaurant_id = r.restaurant_id
WHERE rv.restaurant_id = ?
ORDER BY rv.review_date DESC;


-- Query 13: Fetch all reviews written by the current user, newest first.
-- URL path: GET /profile
-- Used by: ReviewService.getReviewsByUser()
SELECT rv.review_id, u.username, rv.rating, rv.review_text,
       rv.review_date, r.name AS restaurant_name, rv.restaurant_id
FROM reviews rv
JOIN users u ON rv.user_id = u.user_id
JOIN restaurants r ON rv.restaurant_id = r.restaurant_id
WHERE rv.user_id = ?
ORDER BY rv.review_date DESC;


-- Query 14: Check if the current user already has a review for this restaurant
-- before inserting. If a row is found, updateReview is called instead. This enforces one review per user per restaurant.
-- URL path: POST /reviews/add  (internal check inside addReview)
-- Used by: ReviewService.addReview()
SELECT review_id
FROM reviews
WHERE user_id = ?
  AND restaurant_id = ?;


-- Query 15: Insert a new review for a restaurant.
-- URL path: POST /reviews/add
-- Used by: ReviewService.addReview()
INSERT INTO reviews (user_id, restaurant_id, rating, review_text, review_date)
VALUES (?, ?, ?, ?, CURRENT_DATE);


-- Query 16: Update an existing review. user_id check ensures ownership.
-- Also updates review_date to today.
-- URL path: POST /reviews/update
-- Used by: ReviewService.updateReview()
UPDATE reviews
SET rating = ?,
    review_text = ?,
    review_date = CURRENT_DATE
WHERE review_id = ?
  AND user_id = ?;


-- Query 17: Delete a review. user_id check ensures ownership.
-- URL path: POST /reviews/delete
-- Used by: ReviewService.deleteReview()
DELETE FROM reviews
WHERE review_id = ?
  AND user_id = ?;