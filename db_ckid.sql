-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Máy chủ: localhost
-- Thời gian đã tạo: Th1 27, 2026 lúc 07:48 AM
-- Phiên bản máy phục vụ: 10.4.28-MariaDB
-- Phiên bản PHP: 8.0.28

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Cơ sở dữ liệu: `db_ckid`
--

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `customers`
--

CREATE TABLE `customers` (
  `customer_id` int(11) NOT NULL,
  `full_name` varchar(100) DEFAULT NULL,
  `phone` varchar(20) DEFAULT NULL,
  `email` varchar(100) DEFAULT NULL,
  `membership_level` varchar(50) DEFAULT NULL,
  `points` int(11) DEFAULT NULL,
  `register_date` datetime DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Đang đổ dữ liệu cho bảng `customers`
--

INSERT INTO `customers` (`customer_id`, `full_name`, `phone`, `email`, `membership_level`, `points`, `register_date`) VALUES
(26, 'Phong', '0345243432', NULL, NULL, 10, '2026-01-26 19:07:49');

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `employees`
--

CREATE TABLE `employees` (
  `employee_id` varchar(50) NOT NULL,
  `full_name` varchar(100) DEFAULT NULL,
  `image` varchar(255) DEFAULT NULL,
  `role` enum('admin','leader','staff') NOT NULL,
  `phone` varchar(20) DEFAULT NULL,
  `email` varchar(100) DEFAULT NULL,
  `hire_date` date DEFAULT NULL,
  `salary` decimal(15,2) DEFAULT NULL,
  `status` enum('active','inactive') NOT NULL DEFAULT 'active',
  `user` varchar(50) DEFAULT NULL,
  `password` varchar(50) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Đang đổ dữ liệu cho bảng `employees`
--

INSERT INTO `employees` (`employee_id`, `full_name`, `image`, `role`, `phone`, `email`, `hire_date`, `salary`, `status`, `user`, `password`) VALUES
('EMP001', 'Nguyen Van Admin', NULL, 'admin', '0900000001', 'admin@ckid.com', '2023-01-01', 30000000.00, 'active', 'admin', '123456'),
('EMP002', 'Tan', '/Users/fullhouse/Desktop/Tan.jpg', 'leader', '0375275841', 'tangthientan@ckid.com', '2026-01-26', 2000.00, 'active', 'Tan', '123456'),
('EMP003', 'Phong', '/Users/fullhouse/Desktop/ca-phe-cappuccino- la-gi.jpg', 'staff', '0324356743', 'phong@ckid.com', '2026-01-26', 1000.00, 'active', 'phong', '123456'),
('EMP004', 'huy', '/Users/fullhouse/Desktop/cfsua.jpg', 'staff', '0932456321', 'huy@ckid.com', '2026-01-26', 35000.00, 'active', 'huy', '123456');

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `employees_ingredients`
--

CREATE TABLE `employees_ingredients` (
  `taken_date` datetime NOT NULL,
  `ingredient_id` varchar(50) NOT NULL,
  `quantity_taken` decimal(10,2) DEFAULT NULL,
  `employee_id` varchar(50) NOT NULL,
  `ingredient_name` varchar(255) DEFAULT NULL,
  `unit` varchar(50) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Đang đổ dữ liệu cho bảng `employees_ingredients`
--

INSERT INTO `employees_ingredients` (`taken_date`, `ingredient_id`, `quantity_taken`, `employee_id`, `ingredient_name`, `unit`) VALUES
('2026-01-26 15:41:14', 'ING001', 50.00, 'EMP001', 'Fresh Milk', 'lít'),
('2026-01-26 17:36:59', 'ING001', 15.00, 'EMP002', 'Fresh Milk', 'lít'),
('2026-01-26 17:44:31', 'ING001', 15.00, 'EMP002', 'Fresh Milk', 'lít'),
('2026-01-26 19:04:53', 'ING003', 20.00, 'EMP001', 'Coffee', 'kg'),
('2026-01-26 19:23:42', 'ING003', 60.00, 'EMP001', 'Coffee', 'kg'),
('2026-01-26 19:41:07', 'ING003', 20.00, 'EMP002', 'Coffee', 'kg');

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `employees_monthly_salary`
--

CREATE TABLE `employees_monthly_salary` (
  `id` int(20) NOT NULL,
  `employee_id` varchar(50) DEFAULT NULL,
  `name` varchar(255) DEFAULT NULL,
  `month_year` date DEFAULT NULL,
  `base_salary` decimal(15,2) DEFAULT NULL,
  `total_hours_worked` decimal(5,2) DEFAULT NULL,
  `overtime_hours` decimal(5,2) DEFAULT NULL,
  `bonus` decimal(15,2) DEFAULT NULL,
  `deductions` decimal(15,2) DEFAULT NULL,
  `final_salary` decimal(15,2) DEFAULT NULL,
  `generated_date` datetime DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Đang đổ dữ liệu cho bảng `employees_monthly_salary`
--

INSERT INTO `employees_monthly_salary` (`id`, `employee_id`, `name`, `month_year`, `base_salary`, `total_hours_worked`, `overtime_hours`, `bonus`, `deductions`, `final_salary`, `generated_date`) VALUES
(6, 'EMP001', 'Nguyen Van Admin', '2026-01-01', 30000000.00, 2.52, 0.00, 0.00, 0.00, 75599999.43, '2026-01-27 13:32:05'),
(7, 'EMP002', 'Tan', '2026-01-01', 2000.00, 0.53, 0.00, 1000000.00, 300000.00, 701060.00, '2026-01-27 13:32:05'),
(8, 'EMP003', 'Phong', '2026-01-01', 1000.00, 0.95, 0.00, 0.00, 0.00, 950.00, '2026-01-27 13:32:05'),
(9, 'EMP004', 'huy', '2026-01-01', 35000.00, 0.00, 0.00, 0.00, 0.00, 0.00, '2026-01-27 12:49:37');

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `employees_working_time`
--

CREATE TABLE `employees_working_time` (
  `id` int(20) NOT NULL,
  `employee_id` varchar(50) DEFAULT NULL,
  `name` varchar(100) DEFAULT NULL,
  `date` datetime DEFAULT NULL,
  `check_in_time` time DEFAULT NULL,
  `check_out_time` time DEFAULT NULL,
  `total_hours` decimal(5,2) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Đang đổ dữ liệu cho bảng `employees_working_time`
--

INSERT INTO `employees_working_time` (`id`, `employee_id`, `name`, `date`, `check_in_time`, `check_out_time`, `total_hours`) VALUES
(44, 'EMP002', NULL, '2026-01-26 16:39:39', '16:39:39', '16:41:48', 0.04),
(45, 'EMP003', NULL, '2026-01-26 16:42:01', '16:42:01', '16:42:40', 0.01),
(46, 'EMP002', NULL, '2026-01-26 16:47:04', '16:47:04', '16:51:39', 0.08),
(47, 'EMP002', NULL, '2026-01-26 16:52:21', '16:52:21', '16:52:25', 0.00),
(49, 'EMP003', NULL, '2026-01-26 16:53:06', '16:53:06', '16:53:24', 0.01),
(50, 'EMP002', NULL, '2026-01-26 16:53:30', '16:53:30', '16:57:22', 0.06),
(51, 'EMP002', NULL, '2026-01-26 17:36:20', '17:36:20', '17:43:46', 0.12),
(52, 'EMP002', NULL, '2026-01-26 17:44:16', '17:44:16', '17:44:39', 0.01),
(53, 'EMP001', NULL, '2026-01-26 17:44:45', '17:44:45', '17:51:19', 0.11),
(54, 'EMP001', NULL, '2026-01-26 17:51:49', '17:51:49', '17:53:52', 0.03),
(55, 'EMP001', NULL, '2026-01-26 17:54:17', '17:54:17', '17:54:28', 0.00),
(56, 'EMP002', NULL, '2026-01-26 17:54:35', '17:54:35', '17:54:53', 0.01),
(57, 'EMP003', NULL, '2026-01-26 17:55:00', '17:55:00', '18:48:35', 0.89),
(59, 'EMP002', NULL, '2026-01-26 18:53:05', '18:53:05', '18:56:04', 0.05),
(60, 'EMP002', NULL, '2026-01-26 18:58:24', '18:58:24', '18:59:17', 0.01),
(61, 'EMP001', NULL, '2026-01-26 19:03:08', '19:03:08', '19:12:51', 0.16),
(62, 'EMP001', NULL, '2026-01-26 19:13:16', '19:13:16', '19:17:54', 0.08),
(63, 'EMP002', NULL, '2026-01-26 19:17:59', '19:17:59', '19:18:27', 0.01),
(64, 'EMP003', NULL, '2026-01-26 19:18:36', '19:18:36', '19:18:41', 0.00),
(65, 'EMP002', NULL, '2026-01-26 19:18:51', '19:18:51', '19:20:09', 0.02),
(66, 'EMP002', NULL, '2026-01-26 19:20:57', '19:20:57', '19:22:38', 0.03),
(67, 'EMP001', NULL, '2026-01-26 19:23:05', '19:23:05', '19:23:09', 0.00),
(68, 'EMP002', NULL, '2026-01-26 19:23:19', '19:23:19', '19:23:26', 0.00),
(69, 'EMP001', NULL, '2026-01-26 19:23:31', '19:23:31', '19:27:16', 0.06),
(70, 'EMP002', NULL, '2026-01-26 19:28:33', '19:28:33', '19:30:09', 0.03),
(71, 'EMP001', NULL, '2026-01-26 19:30:15', '19:30:15', '19:37:52', 0.13),
(72, 'EMP002', NULL, '2026-01-26 19:38:56', '19:38:56', '19:42:33', 0.06),
(73, 'EMP001', NULL, '2026-01-26 19:42:39', '19:42:39', '19:46:33', 0.07),
(74, 'EMP003', NULL, '2026-01-26 19:46:43', '19:46:43', '19:48:49', 0.04),
(75, 'EMP001', NULL, '2026-01-26 21:01:38', '21:01:38', '21:11:18', 0.16),
(76, 'EMP001', NULL, '2026-01-26 21:11:51', '21:11:51', '21:12:44', 0.01),
(77, 'EMP001', NULL, '2026-01-26 21:13:07', '21:13:07', '21:23:58', 0.18),
(78, 'EMP001', NULL, '2026-01-26 21:24:32', '21:24:32', '21:33:12', 0.14),
(79, 'EMP001', NULL, '2026-01-26 21:33:44', '21:33:44', '21:34:22', 0.01),
(80, 'EMP001', NULL, '2026-01-26 21:35:05', '21:35:05', '22:11:12', 0.60),
(81, 'EMP001', NULL, '2026-01-27 10:56:19', '10:56:19', '10:57:03', 0.01),
(82, 'EMP001', NULL, '2026-01-27 11:03:33', '11:03:33', '11:04:56', 0.02),
(83, 'EMP001', NULL, '2026-01-27 11:19:52', '11:19:52', '11:30:13', 0.17),
(84, 'EMP001', NULL, '2026-01-27 11:30:50', '11:30:50', '11:31:32', 0.01),
(85, 'EMP001', NULL, '2026-01-27 11:36:07', '11:36:07', '11:38:23', 0.04),
(86, 'EMP001', NULL, '2026-01-27 12:44:42', '12:44:42', '12:48:43', 0.07),
(87, 'EMP001', NULL, '2026-01-27 12:49:36', '12:49:36', '12:50:37', 0.02),
(88, 'EMP001', NULL, '2026-01-27 13:11:21', '13:11:21', '13:11:50', 0.01),
(89, 'EMP001', NULL, '2026-01-27 13:12:18', '13:12:18', '13:26:47', 0.24),
(90, 'EMP001', NULL, '2026-01-27 13:32:04', '13:32:04', '13:42:54', 0.18),
(91, 'EMP001', NULL, '2026-01-27 13:44:35', '13:44:35', '13:45:22', 0.01),
(92, 'EMP001', NULL, '2026-01-27 13:45:48', '13:45:48', '13:47:05', 0.02);

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `import_ingredients`
--

CREATE TABLE `import_ingredients` (
  `ingredient_id` varchar(50) NOT NULL,
  `import_date` datetime NOT NULL,
  `ingredient_name` varchar(255) DEFAULT NULL,
  `unit` varchar(50) DEFAULT NULL,
  `quantity_import` decimal(10,2) DEFAULT NULL,
  `employee_id` varchar(50) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Đang đổ dữ liệu cho bảng `import_ingredients`
--

INSERT INTO `import_ingredients` (`ingredient_id`, `import_date`, `ingredient_name`, `unit`, `quantity_import`, `employee_id`) VALUES
('ING001', '2026-01-26 15:40:52', 'Fresh Milk', 'lít', 100.00, 'EMP001'),
('ING003', '2026-01-26 19:04:43', 'Coffee', 'kg', 100.00, 'EMP001');

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `ingredient`
--

CREATE TABLE `ingredient` (
  `ingredient_id` varchar(50) NOT NULL,
  `name` varchar(255) DEFAULT NULL,
  `unit` varchar(50) DEFAULT NULL,
  `unit_price` decimal(15,2) DEFAULT NULL,
  `supplier` varchar(255) DEFAULT NULL,
  `expiry_date` date DEFAULT NULL,
  `safety_stock` int(11) DEFAULT NULL,
  `stock` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Đang đổ dữ liệu cho bảng `ingredient`
--

INSERT INTO `ingredient` (`ingredient_id`, `name`, `unit`, `unit_price`, `supplier`, `expiry_date`, `safety_stock`, `stock`) VALUES
('ING001', 'Fresh Milk', 'lít', 20000.00, 'Supplier A', '2026-01-31', 20, 20),
('ING002', 'Fresh Milk', 'lít', 20000.00, 'Supplier B', '2026-01-31', 20, 0),
('ING003', 'Coffee', 'kg', 70000.00, 'Supplier A', '2028-01-25', 20, 0);

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `notification`
--

CREATE TABLE `notification` (
  `id` bigint(20) NOT NULL,
  `title` varchar(150) NOT NULL,
  `content` varchar(500) NOT NULL,
  `created_at` datetime NOT NULL DEFAULT current_timestamp(),
  `is_read` tinyint(1) NOT NULL DEFAULT 0,
  `event_type` varchar(30) NOT NULL,
  `ref_id` varchar(50) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Đang đổ dữ liệu cho bảng `notification`
--

INSERT INTO `notification` (`id`, `title`, `content`, `created_at`, `is_read`, `event_type`, `ref_id`) VALUES
(1, 'New Ingredient Added', 'Added ING001 - Fresh Milk', '2026-01-26 15:32:23', 1, 'ADD_INGREDIENT', 'ING001'),
(2, 'Nhập kho', 'Đã nhập 100 lít Fresh Milk (ING001)', '2026-01-26 15:40:52', 1, 'IN', 'ING001'),
(3, 'Xuất kho', 'Đã xuất 50 lít Fresh Milk (ING001)', '2026-01-26 15:41:14', 1, 'OUT', 'ING001'),
(4, 'New Ingredient Added', 'Added ING002 - Fresh Milk', '2026-01-26 15:53:30', 1, 'ADD_INGREDIENT', 'ING002'),
(5, 'Xuất kho', 'Đã xuất 15 lít Fresh Milk (ING001)', '2026-01-26 17:36:59', 1, 'OUT', 'ING001'),
(6, 'Xuất kho', 'Đã xuất 15 lít Fresh Milk (ING001)', '2026-01-26 17:44:33', 1, 'OUT', 'ING001'),
(7, 'New Ingredient Added', 'Added ING003 - Coffee', '2026-01-26 19:04:28', 1, 'ADD_INGREDIENT', 'ING003'),
(8, 'Nhập kho', 'Đã nhập 100 kg Coffee (ING003)', '2026-01-26 19:04:43', 1, 'IN', 'ING003'),
(9, 'Xuất kho', 'Đã xuất 20 kg Coffee (ING003)', '2026-01-26 19:04:53', 1, 'OUT', 'ING003'),
(10, 'Xuất kho', 'Đã xuất 60 kg Coffee (ING003)', '2026-01-26 19:23:44', 1, 'OUT', 'ING003'),
(11, 'Xuất kho', 'Đã xuất 20 kg Coffee (ING003)', '2026-01-26 19:41:15', 1, 'OUT', 'ING003');

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `orders`
--

CREATE TABLE `orders` (
  `order_id` int(11) NOT NULL,
  `customer_id` int(11) DEFAULT NULL,
  `employee_id` varchar(50) DEFAULT NULL,
  `order_date` datetime DEFAULT NULL,
  `total_amount` decimal(15,2) DEFAULT NULL,
  `payment_method` varchar(50) DEFAULT NULL,
  `voucher_code` varchar(50) DEFAULT NULL,
  `discount_value` decimal(15,2) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Đang đổ dữ liệu cho bảng `orders`
--

INSERT INTO `orders` (`order_id`, `customer_id`, `employee_id`, `order_date`, `total_amount`, `payment_method`, `voucher_code`, `discount_value`) VALUES
(29, NULL, 'EMP001', '2026-01-26 02:08:13', 55000.00, 'CASH', NULL, 0.00),
(30, 26, 'EMP001', '2026-01-26 19:07:49', 100000.00, 'CASH', NULL, 0.00),
(31, NULL, 'EMP001', '2026-01-26 19:15:26', 250000.00, 'CASH', NULL, 0.00),
(32, NULL, 'EMP001', '2026-01-26 19:17:10', 216000.00, 'CASH', 'SALE20', 54000.00),
(33, NULL, 'EMP002', '2026-01-26 19:40:16', 288000.00, 'CASH', 'SALE20', 72000.00);

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `order_items`
--

CREATE TABLE `order_items` (
  `order_id` int(11) NOT NULL,
  `product_id` varchar(20) NOT NULL,
  `size` enum('M','L') NOT NULL,
  `quantity` int(11) DEFAULT NULL,
  `unit_price` decimal(15,2) DEFAULT NULL,
  `name_product` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Đang đổ dữ liệu cho bảng `order_items`
--

INSERT INTO `order_items` (`order_id`, `product_id`, `size`, `quantity`, `unit_price`, `name_product`) VALUES
(29, 'CF01', 'M', 1, 25000.00, 'Black Coffee'),
(29, 'MT01', 'M', 1, 30000.00, 'Classic Milk Tea'),
(30, 'CF01', 'M', 4, 25000.00, 'Black Coffee'),
(31, 'CF01', 'M', 10, 25000.00, 'Black Coffee'),
(32, 'CF02', 'M', 10, 27000.00, 'Milk Coffee'),
(33, 'MT01', 'M', 1, 30000.00, 'Classic Milk Tea'),
(33, 'MT02', 'M', 10, 33000.00, 'Brown Sugar Milk Tea');

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `product`
--

CREATE TABLE `product` (
  `product_id` varchar(20) NOT NULL,
  `name` varchar(255) DEFAULT NULL,
  `image` varchar(255) DEFAULT NULL,
  `category` varchar(100) DEFAULT NULL,
  `description` text DEFAULT NULL,
  `is_active` tinyint(1) DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Đang đổ dữ liệu cho bảng `product`
--

INSERT INTO `product` (`product_id`, `name`, `image`, `category`, `description`, `is_active`) VALUES
('CF01', 'Black Coffee', '/Users/fullhouse/Downloads/uploads/coffe/black-coffee.jpg', 'COFFEE', 'Classic black coffee', 1),
('CF02', 'Milk Coffee', '/Users/fullhouse/Downloads/uploads/coffe/milk-coffe.jpg', 'Coffee', 'Vietnamese milk coffee', 1),
('CF03', 'Espresso', '/Users/fullhouse/Downloads/uploads/coffe/espresso.png', 'Coffee', 'Strong espresso shot', 1),
('CF04', 'Americano', '/Users/fullhouse/Downloads/uploads/coffe/americano.png', 'Coffee', 'Espresso with hot water', 1),
('CF05', 'Latte', '/Users/fullhouse/Downloads/uploads/coffe/latte.png', 'Coffee', 'Coffee with milk foam', 1),
('CF06', 'Cappuccino', '/Users/fullhouse/Downloads/uploads/coffe/capuchino.jpg', 'Coffee', 'Coffee with milk foam', 1),
('CF07', 'Mocha', '/Users/fullhouse/Downloads/uploads/coffe/mocha.jpg', 'Coffee', 'Chocolate coffee', 1),
('CF08', 'Caramel Macchiato', '/Users/fullhouse/Downloads/uploads/coffe/caramel-macchiato.png', 'Coffee', 'Caramel flavored coffee', 1),
('CF09', 'Cold Brew', '/Users/fullhouse/Downloads/uploads/coffe/cold-brew.png', 'Coffee', 'Cold brew coffee', 1),
('CF10', 'Hazelnut Latte', '/Users/fullhouse/Downloads/uploads/coffe/hazelnut-latte.png', 'Coffee', 'Hazelnut latte', 1),
('CK01', 'Cheesecake', '/Users/fullhouse/Downloads/uploads/cake-snack/cheesecake.png', 'Cake', 'Creamy cheesecake', 1),
('CK02', 'Chocolate Cake', '/Users/fullhouse/Downloads/uploads/cake-snack/chocolatecake.jpg', 'Cake', 'Chocolate cake', 1),
('CK03', 'Tiramisu', '/Users/fullhouse/Downloads/uploads/cake-snack/tiramisu.png', 'Cake', 'Italian tiramisu', 1),
('JU01', 'Orange Juice', '/Users/fullhouse/Downloads/uploads/juice/orange-juice.jpg', 'Juice', 'Fresh orange juice', 1),
('JU02', 'Apple Juice', '/Users/fullhouse/Downloads/uploads/juice/apple-juice.jpg', 'Juice', 'Fresh apple juice', 1),
('JU03', 'Watermelon Juice', '/Users/fullhouse/Downloads/uploads/juice/watermelon-juice.jpg', 'Juice', 'Watermelon juice', 1),
('JU04', 'Pineapple Juice', '/Users/fullhouse/Downloads/uploads/juice/pineapple-juice.png', 'Juice', 'Pineapple juice', 1),
('MT01', 'Classic Milk Tea', '/Users/fullhouse/Downloads/uploads/milktea/milktea.jpg', 'Milk Tea', 'Traditional black milk tea', 1),
('MT02', 'Brown Sugar Milk Tea', '/Users/fullhouse/Downloads/uploads/milktea/brownsugar milktea.jpg', 'Milk Tea', 'Brown sugar milk tea', 1),
('MT03', 'Thai Milk Tea', '/Users/fullhouse/Downloads/uploads/milktea/thai-milktea.jpg', 'Milk Tea', 'Thai style milk tea', 1),
('MT04', 'Matcha Milk Tea', '/Users/fullhouse/Downloads/uploads/milktea/matcha-milktea.png', 'Milk Tea', 'Matcha flavored milk tea', 1),
('MT05', 'Taro Milk Tea', '/Users/fullhouse/Downloads/uploads/milktea/taro-milktea.png', 'Milk Tea', 'Taro milk tea', 1),
('MT06', 'Chocolate Milk Tea', '/Users/fullhouse/Downloads/uploads/milktea/chocolate-milktea.png', 'Milk Tea', 'Chocolate milk tea', 1),
('SM01', 'Strawberry Smoothie', '/Users/fullhouse/Downloads/uploads/smoothie/strawberry-smoothie.jpg', 'Smoothie', 'Strawberry smoothie', 1),
('SM02', 'Mango Smoothie', '/Users/fullhouse/Downloads/uploads/smoothie/mango-smoothie.png', 'Smoothie', 'Mango smoothie', 1),
('SM03', 'Blueberry Smoothie', '/Users/fullhouse/Downloads/uploads/smoothie/blueberry-smoothie.jpg', 'Smoothie', 'Blueberry smoothie', 1),
('SM04', 'Banana Smoothie', '/Users/fullhouse/Downloads/uploads/smoothie/banana-smoothie.jpg', 'Smoothie', 'Banana smoothie', 1),
('SN01', 'French Fries', '/Users/fullhouse/Downloads/uploads/cake-snack/french-fries.jpg', 'Snack', 'Crispy fries', 1),
('SN02', 'Chicken Nuggets', '/Users/fullhouse/Downloads/uploads/cake-snack/chicken-nugget.png', 'Snack', 'Chicken nuggets', 1),
('SN03', 'Cheese Ball', '/Users/fullhouse/Downloads/uploads/cake-snack/cheese-ball.jpg', 'Snack', 'Cheese balls', 1);

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `product_size`
--

CREATE TABLE `product_size` (
  `product_id` varchar(20) NOT NULL,
  `size` enum('S','M','L') NOT NULL,
  `price` decimal(15,2) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Đang đổ dữ liệu cho bảng `product_size`
--

INSERT INTO `product_size` (`product_id`, `size`, `price`) VALUES
('CF01', 'S', 20000.00),
('CF01', 'M', 25000.00),
('CF01', 'L', 30000.00),
('CF02', 'S', 22000.00),
('CF02', 'M', 27000.00),
('CF02', 'L', 32000.00),
('CF03', 'S', 25000.00),
('CF03', 'M', 30000.00),
('CF03', 'L', 35000.00),
('CF04', 'S', 26000.00),
('CF04', 'M', 31000.00),
('CF04', 'L', 36000.00),
('CF05', 'S', 30000.00),
('CF05', 'M', 35000.00),
('CF05', 'L', 40000.00),
('CF06', 'S', 30000.00),
('CF06', 'M', 35000.00),
('CF06', 'L', 40000.00),
('CF07', 'S', 32000.00),
('CF07', 'M', 37000.00),
('CF07', 'L', 42000.00),
('CF08', 'S', 35000.00),
('CF08', 'M', 40000.00),
('CF08', 'L', 45000.00),
('CF09', 'S', 30000.00),
('CF09', 'M', 35000.00),
('CF09', 'L', 40000.00),
('CF10', 'S', 32000.00),
('CF10', 'M', 37000.00),
('CF10', 'L', 42000.00),
('CK01', 'M', 45000.00),
('CK01', 'L', 45000.00),
('CK02', 'M', 40000.00),
('CK02', 'L', 45000.00),
('CK03', 'M', 48000.00),
('CK03', 'L', 45000.00),
('JU01', 'S', 25000.00),
('JU01', 'M', 30000.00),
('JU01', 'L', 35000.00),
('JU02', 'S', 25000.00),
('JU02', 'M', 30000.00),
('JU02', 'L', 35000.00),
('JU03', 'S', 23000.00),
('JU03', 'M', 28000.00),
('JU03', 'L', 33000.00),
('JU04', 'S', 24000.00),
('JU04', 'M', 29000.00),
('JU04', 'L', 34000.00),
('MT01', 'S', 25000.00),
('MT01', 'M', 30000.00),
('MT01', 'L', 35000.00),
('MT02', 'S', 28000.00),
('MT02', 'M', 33000.00),
('MT02', 'L', 38000.00),
('MT03', 'S', 27000.00),
('MT03', 'M', 32000.00),
('MT03', 'L', 37000.00),
('MT04', 'S', 30000.00),
('MT04', 'M', 35000.00),
('MT04', 'L', 40000.00),
('MT05', 'S', 29000.00),
('MT05', 'M', 34000.00),
('MT05', 'L', 39000.00),
('MT06', 'S', 28000.00),
('MT06', 'M', 33000.00),
('MT06', 'L', 38000.00),
('SM01', 'S', 30000.00),
('SM01', 'M', 35000.00),
('SM01', 'L', 40000.00),
('SM02', 'S', 30000.00),
('SM02', 'M', 35000.00),
('SM02', 'L', 40000.00),
('SM03', 'S', 32000.00),
('SM03', 'M', 37000.00),
('SM03', 'L', 42000.00),
('SM04', 'S', 28000.00),
('SM04', 'M', 33000.00),
('SM04', 'L', 38000.00),
('SN01', 'M', 30000.00),
('SN01', 'L', 30000.00),
('SN02', 'M', 35000.00),
('SN02', 'L', 35000.00),
('SN03', 'M', 32000.00),
('SN03', 'L', 32000.00);

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `voucher`
--

CREATE TABLE `voucher` (
  `voucher_id` int(20) NOT NULL,
  `code` varchar(50) DEFAULT NULL,
  `description` varchar(255) DEFAULT NULL,
  `discount_type` varchar(20) DEFAULT NULL,
  `discount_value` decimal(15,2) DEFAULT NULL,
  `min_order_value` decimal(15,2) DEFAULT NULL,
  `start_date` datetime DEFAULT NULL,
  `end_date` datetime DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Đang đổ dữ liệu cho bảng `voucher`
--

INSERT INTO `voucher` (`voucher_id`, `code`, `description`, `discount_type`, `discount_value`, `min_order_value`, `start_date`, `end_date`) VALUES
(4, 'SALE20', '', 'PERCENT', 20.00, 100000.00, '2026-01-26 00:00:00', '2026-01-26 23:59:00');

--
-- Chỉ mục cho các bảng đã đổ
--

--
-- Chỉ mục cho bảng `customers`
--
ALTER TABLE `customers`
  ADD PRIMARY KEY (`customer_id`),
  ADD UNIQUE KEY `uq_customers_phone` (`phone`);

--
-- Chỉ mục cho bảng `employees`
--
ALTER TABLE `employees`
  ADD PRIMARY KEY (`employee_id`);

--
-- Chỉ mục cho bảng `employees_ingredients`
--
ALTER TABLE `employees_ingredients`
  ADD PRIMARY KEY (`taken_date`,`ingredient_id`,`employee_id`),
  ADD KEY `ingredient_id` (`ingredient_id`),
  ADD KEY `employee_id` (`employee_id`);

--
-- Chỉ mục cho bảng `employees_monthly_salary`
--
ALTER TABLE `employees_monthly_salary`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uk_emp_month` (`employee_id`,`month_year`);

--
-- Chỉ mục cho bảng `employees_working_time`
--
ALTER TABLE `employees_working_time`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uk_emp_date` (`employee_id`,`date`);

--
-- Chỉ mục cho bảng `import_ingredients`
--
ALTER TABLE `import_ingredients`
  ADD PRIMARY KEY (`ingredient_id`,`import_date`),
  ADD KEY `employee_id` (`employee_id`);

--
-- Chỉ mục cho bảng `ingredient`
--
ALTER TABLE `ingredient`
  ADD PRIMARY KEY (`ingredient_id`);

--
-- Chỉ mục cho bảng `notification`
--
ALTER TABLE `notification`
  ADD PRIMARY KEY (`id`);

--
-- Chỉ mục cho bảng `orders`
--
ALTER TABLE `orders`
  ADD PRIMARY KEY (`order_id`),
  ADD KEY `orders_ibfk_1` (`customer_id`),
  ADD KEY `orders_ibfk_2` (`employee_id`);

--
-- Chỉ mục cho bảng `order_items`
--
ALTER TABLE `order_items`
  ADD PRIMARY KEY (`order_id`,`product_id`),
  ADD KEY `order_items_ibfk_2` (`product_id`);

--
-- Chỉ mục cho bảng `product`
--
ALTER TABLE `product`
  ADD PRIMARY KEY (`product_id`);

--
-- Chỉ mục cho bảng `product_size`
--
ALTER TABLE `product_size`
  ADD PRIMARY KEY (`product_id`,`size`);

--
-- Chỉ mục cho bảng `voucher`
--
ALTER TABLE `voucher`
  ADD PRIMARY KEY (`voucher_id`);

--
-- AUTO_INCREMENT cho các bảng đã đổ
--

--
-- AUTO_INCREMENT cho bảng `customers`
--
ALTER TABLE `customers`
  MODIFY `customer_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=27;

--
-- AUTO_INCREMENT cho bảng `employees_monthly_salary`
--
ALTER TABLE `employees_monthly_salary`
  MODIFY `id` int(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=29;

--
-- AUTO_INCREMENT cho bảng `employees_working_time`
--
ALTER TABLE `employees_working_time`
  MODIFY `id` int(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=93;

--
-- AUTO_INCREMENT cho bảng `notification`
--
ALTER TABLE `notification`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=12;

--
-- AUTO_INCREMENT cho bảng `orders`
--
ALTER TABLE `orders`
  MODIFY `order_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=34;

--
-- AUTO_INCREMENT cho bảng `voucher`
--
ALTER TABLE `voucher`
  MODIFY `voucher_id` int(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- Các ràng buộc cho các bảng đã đổ
--

--
-- Các ràng buộc cho bảng `employees_ingredients`
--
ALTER TABLE `employees_ingredients`
  ADD CONSTRAINT `employees_ingredients_ibfk_1` FOREIGN KEY (`ingredient_id`) REFERENCES `ingredient` (`ingredient_id`),
  ADD CONSTRAINT `employees_ingredients_ibfk_2` FOREIGN KEY (`employee_id`) REFERENCES `employees` (`employee_id`);

--
-- Các ràng buộc cho bảng `employees_monthly_salary`
--
ALTER TABLE `employees_monthly_salary`
  ADD CONSTRAINT `employees_monthly_salary_ibfk_1` FOREIGN KEY (`employee_id`) REFERENCES `employees` (`employee_id`);

--
-- Các ràng buộc cho bảng `employees_working_time`
--
ALTER TABLE `employees_working_time`
  ADD CONSTRAINT `employees_working_time_ibfk_1` FOREIGN KEY (`employee_id`) REFERENCES `employees` (`employee_id`);

--
-- Các ràng buộc cho bảng `import_ingredients`
--
ALTER TABLE `import_ingredients`
  ADD CONSTRAINT `import_ingredients_ibfk_1` FOREIGN KEY (`ingredient_id`) REFERENCES `ingredient` (`ingredient_id`),
  ADD CONSTRAINT `import_ingredients_ibfk_2` FOREIGN KEY (`employee_id`) REFERENCES `employees` (`employee_id`);

--
-- Các ràng buộc cho bảng `orders`
--
ALTER TABLE `orders`
  ADD CONSTRAINT `orders_ibfk_1` FOREIGN KEY (`customer_id`) REFERENCES `customers` (`customer_id`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `orders_ibfk_2` FOREIGN KEY (`employee_id`) REFERENCES `employees` (`employee_id`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Các ràng buộc cho bảng `order_items`
--
ALTER TABLE `order_items`
  ADD CONSTRAINT `order_items_ibfk_1` FOREIGN KEY (`order_id`) REFERENCES `orders` (`order_id`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `order_items_ibfk_2` FOREIGN KEY (`product_id`) REFERENCES `product` (`product_id`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Các ràng buộc cho bảng `product_size`
--
ALTER TABLE `product_size`
  ADD CONSTRAINT `product_size_ibfk_1` FOREIGN KEY (`product_id`) REFERENCES `product` (`product_id`) ON DELETE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
