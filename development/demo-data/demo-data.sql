--
-- PostgreSQL database dump
--

-- Dumped from database version 17.5 (Homebrew)
-- Dumped by pg_dump version 17.5 (Homebrew)

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

--
-- Data for Name: province; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.province (id, name) FROM stdin;
1	Thành phố Cần Thơ
2	Thành phố Huế
3	Thành phố Hà Nội
4	Thành phố Hải Phòng
5	Thành phố Hồ Chí Minh
6	Thành phố Đà Nẵng
7	Tỉnh An Giang
8	Tỉnh Bắc Ninh
9	Tỉnh Cao Bằng
10	Tỉnh Cà Mau
11	Tỉnh Gia Lai
12	Tỉnh Hà Tĩnh
13	Tỉnh Hưng Yên
14	Tỉnh Khánh Hòa
15	Tỉnh Lai Châu
16	Tỉnh Lào Cai
17	Tỉnh Lâm Đồng
18	Tỉnh Lạng Sơn
19	Tỉnh Nghệ An
20	Tỉnh Ninh Bình
21	Tỉnh Phú Thọ
22	Tỉnh Quảng Ngãi
23	Tỉnh Quảng Ninh
24	Tỉnh Quảng Trị
25	Tỉnh Sơn La
26	Tỉnh Thanh Hóa
27	Tỉnh Thái Nguyên
28	Tỉnh Tuyên Quang
29	Tỉnh Tây Ninh
30	Tỉnh Vĩnh Long
31	Tỉnh Điện Biên
32	Tỉnh Đắk Lắk
33	Tỉnh Đồng Nai
34	Tỉnh Đồng Tháp
\.


--
-- Data for Name: ward; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.ward (id, name, province_id) FROM stdin;
31150	Phường An Bình	1
31168	Phường Bình Thủy	1
31120	Phường Cái Khế	1
31186	Phường Cái Răng	1
31201	Phường Hưng Phú	1
31789	Phường Khánh Hòa	1
31473	Phường Long Bình	1
31471	Phường Long Mỹ	1
31480	Phường Long Phú 1	1
31183	Phường Long Tuyền	1
31753	Phường Mỹ Quới	1
31684	Phường Mỹ Xuyên	1
31340	Phường Ngã Bảy	1
31732	Phường Ngã Năm	1
31135	Phường Ninh Kiều	1
31510	Phường Phú Lợi	1
31162	Phường Phước Thới	1
31507	Phường Sóc Trăng	1
31228	Phường Thuận Hưng	1
31207	Phường Thốt Nốt	1
31174	Phường Thới An Đông	1
31157	Phường Thới Long	1
31217	Phường Trung Nhứt	1
31147	Phường Tân An	1
31213	Phường Tân Lộc	1
31783	Phường Vĩnh Châu	1
31804	Phường Vĩnh Phước	1
31321	Phường Vị Thanh	1
31333	Phường Vị Tân	1
31153	Phường Ô Môn	1
31411	Phường Đại Thành	1
31531	Xã An Lạc Thôn	1
31594	Xã An Ninh	1
31615	Xã An Thạnh	1
31366	Xã Châu Thành	1
31633	Xã Cù Lao Dung	1
31261	Xã Cờ Đỏ	1
31726	Xã Gia Hòa	1
31396	Xã Hiệp Hưng	1
31393	Xã Hòa An	1
31717	Xã Hòa Tú	1
31338	Xã Hỏa Lựu	1
31570	Xã Hồ Đắc Kiện	1
31528	Xã Kế Sách	1
31810	Xã Lai Hòa	1
31675	Xã Liêu Tú	1
31579	Xã Long Hưng	1
31639	Xã Long Phú	1
31759	Xã Lâm Tân	1
31492	Xã Lương Tâm	1
31679	Xã Lịch Hội Thượng	1
31591	Xã Mỹ Hương	1
31603	Xã Mỹ Phước	1
31567	Xã Mỹ Tú	1
31723	Xã Ngọc Tố	1
31708	Xã Nhu Gia	1
31552	Xã Nhơn Mỹ	1
31315	Xã Nhơn Ái	1
31537	Xã Phong Nẫm	1
31299	Xã Phong Điền	1
31378	Xã Phú Hữu	1
31756	Xã Phú Lộc	1
31569	Xã Phú Tâm	1
31426	Xã Phương Bình	1
31420	Xã Phụng Hiệp	1
31582	Xã Thuận Hòa	1
31231	Xã Thạnh An	1
31408	Xã Thạnh Hòa	1
31249	Xã Thạnh Phú	1
31246	Xã Thạnh Quới	1
31699	Xã Thạnh Thới An	1
31360	Xã Thạnh Xuân	1
31540	Xã Thới An Hội	1
31264	Xã Thới Hưng	1
31258	Xã Thới Lai	1
31255	Xã Trung Hưng	1
31654	Xã Trường Khánh	1
31309	Xã Trường Long	1
31348	Xã Trường Long Tây	1
31288	Xã Trường Thành	1
31294	Xã Trường Xuân	1
31673	Xã Trần Đề	1
31687	Xã Tài Văn	1
31399	Xã Tân Bình	1
31342	Xã Tân Hòa	1
31741	Xã Tân Long	1
31432	Xã Tân Phước Hưng	1
31666	Xã Tân Thạnh	1
31795	Xã Vĩnh Hải	1
31777	Xã Vĩnh Lợi	1
31453	Xã Vĩnh Thuận Đông	1
31232	Xã Vĩnh Thạnh	1
31237	Xã Vĩnh Trinh	1
31459	Xã Vĩnh Tường	1
31489	Xã Vĩnh Viễn	1
31465	Xã Vị Thanh 1	1
31441	Xã Vị Thủy	1
31495	Xã Xà Phiên	1
31273	Xã Đông Hiệp	1
31369	Xã Đông Phước	1
31282	Xã Đông Thuận	1
31561	Xã Đại Hải	1
31645	Xã Đại Ngãi	1
19815	Phường An Cựu	2
19909	Phường Dương Nỗ	2
20014	Phường Hóa Châu	2
19804	Phường Hương An	2
19975	Phường Hương Thủy	2
19996	Phường Hương Trà	2
19774	Phường Kim Long	2
20017	Phường Kim Trà	2
19930	Phường Mỹ Thượng	2
19831	Phường Phong Dinh	2
19828	Phường Phong Phú	2
19873	Phường Phong Quảng	2
19858	Phường Phong Thái	2
19819	Phường Phong Điền	2
19960	Phường Phú Bài	2
19753	Phường Phú Xuân	2
19969	Phường Thanh Thủy	2
19900	Phường Thuận An	2
19789	Phường Thuận Hóa	2
19813	Phường Thủy Xuân	2
19777	Phường Vỹ Dạ	2
20056	Xã A Lưới 1	2
20044	Xã A Lưới 2	2
20071	Xã A Lưới 3	2
20101	Xã A Lưới 4	2
20050	Xã A Lưới 5	2
20035	Xã Bình Điền	2
20137	Xã Chân Mây - Lăng Cô	2
20131	Xã Hưng Lộc	2
20161	Xã Khe Tre	2
20182	Xã Long Quảng	2
20140	Xã Lộc An	2
20179	Xã Nam Đông	2
19918	Xã Phú Hồ	2
20107	Xã Phú Lộc	2
19942	Xã Phú Vang	2
19945	Xã Phú Vinh	2
19867	Xã Quảng Điền	2
20122	Xã Vinh Lộc	2
19885	Xã Đan Điền	2
4	Phường Ba Đình	3
292	Phường Bạch Mai	3
118	Phường Bồ Đề	3
10015	Phường Chương Mỹ	3
166	Phường Cầu Giấy	3
82	Phường Cửa Nam	3
9886	Phường Dương Nội	3
25	Phường Giảng Võ	3
256	Phường Hai Bà Trưng	3
70	Phường Hoàn Kiếm	3
337	Phường Hoàng Liệt	3
331	Phường Hoàng Mai	3
9556	Phường Hà Đông	3
97	Phường Hồng Hà	3
364	Phường Khương Đình	3
229	Phường Kim Liên	3
9552	Phường Kiến Hưng	3
145	Phường Long Biên	3
199	Phường Láng	3
328	Phường Lĩnh Nam	3
160	Phường Nghĩa Đô	3
8	Phường Ngọc Hà	3
619	Phường Phú Diễn	3
9568	Phường Phú Lương	3
91	Phường Phú Thượng	3
136	Phường Phúc Lợi	3
352	Phường Phương Liệt	3
9574	Phường Sơn Tây	3
643	Phường Thanh Liệt	3
367	Phường Thanh Xuân	3
598	Phường Thượng Cát	3
103	Phường Tây Hồ	3
634	Phường Tây Mỗ	3
613	Phường Tây Tựu	3
9604	Phường Tùng Thiện	3
322	Phường Tương Mai	3
592	Phường Từ Liêm	3
127	Phường Việt Hưng	3
226	Phường Văn Miếu - Quốc Tử Giám	3
301	Phường Vĩnh Hưng	3
283	Phường Vĩnh Tuy	3
622	Phường Xuân Phương	3
611	Phường Xuân Đỉnh	3
175	Phường Yên Hòa	3
9562	Phường Yên Nghĩa	3
340	Phường Yên Sở	3
190	Phường Ô Chợ Dừa	3
602	Phường Đông Ngạc	3
637	Phường Đại Mỗ	3
316	Phường Định Công	3
235	Phường Đống Đa	3
9877	Xã An Khánh	3
9700	Xã Ba Vì	3
577	Xã Bát Tràng	3
10126	Xã Bình Minh	3
9676	Xã Bất Bạt	3
10330	Xã Chuyên Mỹ	3
10237	Xã Chương Dương	3
9634	Xã Cổ Đô	3
10180	Xã Dân Hòa	3
9856	Xã Dương Hòa	3
565	Xã Gia Lâm	3
9832	Xã Hoài Đức	3
9772	Xã Hát Môn	3
9988	Xã Hòa Lạc	3
10096	Xã Hòa Phú	3
10417	Xã Hòa Xá	3
9931	Xã Hưng Đạo	3
10489	Xã Hương Sơn	3
9982	Xã Hạ Bằng	3
10465	Xã Hồng Sơn	3
10210	Xã Hồng Vân	3
382	Xã Kim Anh	3
9910	Xã Kiều Phú	3
9787	Xã Liên Minh	3
9661	Xã Minh Châu	3
9022	Xã Mê Linh	3
10441	Xã Mỹ Đức	3
685	Xã Nam Phù	3
679	Xã Ngọc Hồi	3
433	Xã Nội Bài	3
541	Xã Phù Đổng	3
9952	Xã Phú Cát	3
10030	Xã Phú Nghĩa	3
10273	Xã Phú Xuyên	3
9739	Xã Phúc Lộc	3
10459	Xã Phúc Sơn	3
466	Xã Phúc Thịnh	3
9715	Xã Phúc Thọ	3
10279	Xã Phượng Dực	3
8974	Xã Quang Minh	3
10072	Xã Quảng Bị	3
9619	Xã Quảng Oai	3
9895	Xã Quốc Oai	3
9694	Xã Suối Hai	3
376	Xã Sóc Sơn	3
9871	Xã Sơn Đồng	3
10144	Xã Tam Hưng	3
10114	Xã Thanh Oai	3
640	Xã Thanh Trì	3
493	Xã Thiên Lộc	3
562	Xã Thuận An	3
475	Xã Thư Lâm	3
10183	Xã Thường Tín	3
10231	Xã Thượng Phúc	3
9955	Xã Thạch Thất	3
8995	Xã Tiến Thắng	3
385	Xã Trung Giã	3
10081	Xã Trần Phú	3
10003	Xã Tây Phương	3
10354	Xã Vân Đình	3
508	Xã Vĩnh Thanh	3
9664	Xã Vật Lại	3
10045	Xã Xuân Mai	3
9706	Xã Yên Bài	3
8980	Xã Yên Lãng	3
4930	Xã Yên Xuân	3
9817	Xã Ô Diên	3
430	Xã Đa Phúc	3
9784	Xã Đan Phượng	3
9616	Xã Đoài Phương	3
454	Xã Đông Anh	3
664	Xã Đại Thanh	3
10342	Xã Đại Xuyên	3
10402	Xã Ứng Hòa	3
10369	Xã Ứng Thiên	3
11407	Phường An Biên	4
11581	Phường An Dương	4
11617	Phường An Hải	4
11593	Phường An Phong	4
11473	Phường Bạch Đằng	4
10678	Phường Bắc An Phụ	4
10549	Phường Chu Văn An	4
10546	Phường Chí Linh	4
11692	Phường Dương Kinh	4
11359	Phường Gia Viên	4
11533	Phường Hòa Bình	4
11689	Phường Hưng Đạo	4
11413	Phường Hải An	4
10525	Phường Hải Dương	4
11602	Phường Hồng An	4
11311	Phường Hồng Bàng	4
10675	Phường Kinh Môn	4
11443	Phường Kiến An	4
11383	Phường Lê Chân	4
10532	Phường Lê Thanh Nghị	4
11506	Phường Lê Ích Mộc	4
10603	Phường Lê Đại Hành	4
11488	Phường Lưu Kiếm	4
11542	Phường Nam Triệu	4
11737	Phường Nam Đồ Sơn	4
10837	Phường Nam Đồng	4
10552	Phường Nguyễn Trãi	4
10744	Phường Nguyễn Đại Năng	4
11329	Phường Ngô Quyền	4
10714	Phường Nhị Chiểu	4
11446	Phường Phù Liễn	4
10726	Phường Phạm Sư Mạnh	4
11557	Phường Thiên Hương	4
10507	Phường Thành Đông	4
11002	Phường Thạch Khôi	4
11560	Phường Thủy Nguyên	4
10570	Phường Trần Hưng Đạo	4
10729	Phường Trần Liễu	4
10573	Phường Trần Nhân Tông	4
10537	Phường Tân Hưng	4
10891	Phường Tứ Minh	4
10543	Phường Việt Hòa	4
10660	Phường Ái Quốc	4
11411	Phường Đông Hải	4
11455	Phường Đồ Sơn	4
11674	Xã An Hưng	4
11668	Xã An Khánh	4
11629	Xã An Lão	4
10645	Xã An Phú	4
11647	Xã An Quang	4
10792	Xã An Thành	4
11635	Xã An Trường	4
10966	Xã Bình Giang	4
11254	Xã Bắc Thanh Miện	4
11131	Xã Chí Minh	4
11806	Xã Chấn Hưng	4
10888	Xã Cẩm Giang	4
10903	Xã Cẩm Giàng	4
10999	Xã Gia Lộc	4
11050	Xã Gia Phúc	4
10816	Xã Hà Bắc	4
10843	Xã Hà Nam	4
10846	Xã Hà Tây	4
10882	Xã Hà Đông	4
11809	Xã Hùng Thắng	4
11257	Xã Hải Hưng	4
11218	Xã Hồng Châu	4
10615	Xã Hợp Tiến	4
11224	Xã Khúc Thừa Dụ	4
10804	Xã Kim Thành	4
11728	Xã Kiến Hưng	4
11749	Xã Kiến Hải	4
11725	Xã Kiến Minh	4
11680	Xã Kiến Thụy	4
10945	Xã Kẻ Sặt	4
10756	Xã Lai Khê	4
11140	Xã Lạc Phượng	4
10930	Xã Mao Điền	4
10705	Xã Nam An Phụ	4
10606	Xã Nam Sách	4
11284	Xã Nam Thanh Miện	4
11713	Xã Nghi Dương	4
11146	Xã Nguyên Giáp	4
11911	Xã Nguyễn Bỉnh Khiêm	4
11242	Xã Nguyễn Lương Bằng	4
11203	Xã Ninh Giang	4
10750	Xã Phú Thái	4
11761	Xã Quyết Thắng	4
10813	Xã Thanh Hà	4
11239	Xã Thanh Miện	4
10642	Xã Thái Tân	4
10993	Xã Thượng Hồng	4
11755	Xã Tiên Lãng	4
11791	Xã Tiên Minh	4
11065	Xã Trường Tân	4
10633	Xã Trần Phú	4
10909	Xã Tuệ Tĩnh	4
11167	Xã Tân An	4
11113	Xã Tân Kỳ	4
11779	Xã Tân Minh	4
11074	Xã Tứ Kỳ	4
11503	Xã Việt Khê	4
11887	Xã Vĩnh Am	4
11824	Xã Vĩnh Bảo	4
11848	Xã Vĩnh Hòa	4
11875	Xã Vĩnh Hải	4
11164	Xã Vĩnh Lại	4
11842	Xã Vĩnh Thuận	4
11836	Xã Vĩnh Thịnh	4
11020	Xã Yết Kiêu	4
10972	Xã Đường An	4
11086	Xã Đại Sơn	4
11948	Đặc khu Bạch Long Vĩ	4
11914	Đặc khu Cát Hải	4
26882	Phường An Hội Tây	5
26878	Phường An Hội Đông	5
27094	Phường An Khánh	5
27460	Phường An Lạc	5
26876	Phường An Nhơn	5
25975	Phường An Phú	5
26767	Phường An Phú Đông	5
27316	Phường An Đông	5
26560	Phường Bà Rịa	5
27154	Phường Bàn Cờ	5
25915	Phường Bình Cơ	5
25760	Phường Bình Dương	5
25987	Phường Bình Hòa	5
27439	Phường Bình Hưng Hòa	5
26905	Phường Bình Lợi Trung	5
27364	Phường Bình Phú	5
26911	Phường Bình Quới	5
26929	Phường Bình Thạnh	5
27232	Phường Bình Thới	5
27373	Phường Bình Tiên	5
27097	Phường Bình Trưng	5
27448	Phường Bình Trị Đông	5
27442	Phường Bình Tân	5
27367	Phường Bình Tây	5
27424	Phường Bình Đông	5
26983	Phường Bảy Hiền	5
25813	Phường Bến Cát	5
26743	Phường Bến Thành	5
25771	Phường Chánh Hiệp	5
27418	Phường Chánh Hưng	5
25837	Phường Chánh Phú Hòa	5
27343	Phường Chợ Lớn	5
27301	Phường Chợ Quán	5
27112	Phường Cát Lái	5
27058	Phường Cầu Kiệu	5
26758	Phường Cầu Ông Lãnh	5
27169	Phường Diên Hồng	5
25942	Phường Dĩ An	5
26944	Phường Gia Định	5
26884	Phường Gò Vấp	5
26809	Phường Hiệp Bình	5
27211	Phường Hòa Bình	5
27163	Phường Hòa Hưng	5
25849	Phường Hòa Lợi	5
26890	Phường Hạnh Thông	5
27265	Phường Khánh Hội	5
26800	Phường Linh Xuân	5
26833	Phường Long Bình	5
26566	Phường Long Hương	5
25840	Phường Long Nguyên	5
26857	Phường Long Phước	5
26860	Phường Long Trường	5
25966	Phường Lái Thiêu	5
27238	Phường Minh Phụng	5
27142	Phường Nhiêu Lộc	5
25768	Phường Phú An	5
27349	Phường Phú Lâm	5
25750	Phường Phú Lợi	5
26704	Phường Phú Mỹ	5
27073	Phường Phú Nhuận	5
27484	Phường Phú Thuận	5
27028	Phường Phú Thạnh	5
27226	Phường Phú Thọ	5
27022	Phường Phú Thọ Hòa	5
27427	Phường Phú Định	5
26848	Phường Phước Long	5
26542	Phường Phước Thắng	5
26536	Phường Rạch Dừa	5
26740	Phường Sài Gòn	5
26803	Phường Tam Bình	5
26572	Phường Tam Long	5
26526	Phường Tam Thắng	5
25978	Phường Thuận An	5
25969	Phường Thuận Giao	5
26898	Phường Thông Tây Hội	5
26956	Phường Thạnh Mỹ Tây	5
26773	Phường Thới An	5
25846	Phường Thới Hòa	5
25747	Phường Thủ Dầu Một	5
26824	Phường Thủ Đức	5
26785	Phường Trung Mỹ Tây	5
27004	Phường Tân Bình	5
25920	Phường Tân Hiệp	5
26995	Phường Tân Hòa	5
27475	Phường Tân Hưng	5
26710	Phường Tân Hải	5
25891	Phường Tân Khánh	5
27487	Phường Tân Mỹ	5
27031	Phường Tân Phú	5
26713	Phường Tân Phước	5
27007	Phường Tân Sơn	5
26977	Phường Tân Sơn Hòa	5
27019	Phường Tân Sơn Nhì	5
26968	Phường Tân Sơn Nhất	5
27478	Phường Tân Thuận	5
26725	Phường Tân Thành	5
26782	Phường Tân Thới Hiệp	5
27457	Phường Tân Tạo	5
25888	Phường Tân Uyên	5
25945	Phường Tân Đông Hiệp	5
26737	Phường Tân Định	5
25843	Phường Tây Nam	5
27013	Phường Tây Thạnh	5
26842	Phường Tăng Nhơn Phú	5
30673	Xã Hội An	7
27286	Phường Vĩnh Hội	5
25912	Phường Vĩnh Tân	5
26506	Phường Vũng Tàu	5
27190	Phường Vườn Lài	5
27139	Phường Xuân Hòa	5
27259	Phường Xóm Chiếu	5
25951	Phường Đông Hòa	5
26791	Phường Đông Hưng Thuận	5
27043	Phường Đức Nhuận	5
25867	Xã An Long	5
27508	Xã An Nhơn Tây	5
27673	Xã An Thới Đông	5
27592	Xã Bà Điểm	5
25822	Xã Bàu Bàng	5
26638	Xã Bàu Lâm	5
27637	Xã Bình Chánh	5
26656	Xã Bình Châu	5
26590	Xã Bình Giã	5
27619	Xã Bình Hưng	5
27667	Xã Bình Khánh	5
27610	Xã Bình Lợi	5
27544	Xã Bình Mỹ	5
25906	Xã Bắc Tân Uyên	5
26728	Xã Châu Pha	5
26596	Xã Châu Đức	5
27664	Xã Cần Giờ	5
27553	Xã Củ Chi	5
25777	Xã Dầu Tiếng	5
27658	Xã Hiệp Phước	5
26647	Xã Hòa Hiệp	5
26641	Xã Hòa Hội	5
27559	Xã Hóc Môn	5
27628	Xã Hưng Long	5
26620	Xã Hồ Tràm	5
26608	Xã Kim Long	5
25792	Xã Long Hòa	5
26662	Xã Long Hải	5
26545	Xã Long Sơn	5
26659	Xã Long Điền	5
25780	Xã Minh Thạnh	5
26617	Xã Nghĩa Thành	5
26575	Xã Ngãi Giao	5
27511	Xã Nhuận Đức	5
27655	Xã Nhà Bè	5
25858	Xã Phú Giáo	5
27541	Xã Phú Hòa Đông	5
25882	Xã Phước Hòa	5
26686	Xã Phước Hải	5
25864	Xã Phước Thành	5
25807	Xã Thanh An	5
27526	Xã Thái Mỹ	5
25909	Xã Thường Tân	5
27676	Xã Thạnh An	5
25819	Xã Trừ Văn Thố	5
27496	Xã Tân An Hội	5
27595	Xã Tân Nhựt	5
27604	Xã Tân Vĩnh Lộc	5
27601	Xã Vĩnh Lộc	5
26632	Xã Xuyên Mộc	5
26584	Xã Xuân Sơn	5
27577	Xã Xuân Thới Sơn	5
27568	Xã Đông Thạnh	5
26680	Xã Đất Đỏ	5
26732	Đặc khu Côn Đảo	5
20275	Phường An Hải	6
20305	Phường An Khê	6
20575	Phường An Thắng	6
20335	Phường Bàn Thạch	6
20260	Phường Cẩm Lệ	6
20257	Phường Hòa Cường	6
20200	Phường Hòa Khánh	6
20314	Phường Hòa Xuân	6
20350	Phường Hương Trà	6
20242	Phường Hải Châu	6
20194	Phường Hải Vân	6
20410	Phường Hội An	6
20401	Phường Hội An Tây	6
20413	Phường Hội An Đông	6
20197	Phường Liên Chiểu	6
20285	Phường Ngũ Hành Sơn	6
20356	Phường Quảng Phú	6
20263	Phường Sơn Trà	6
20341	Phường Tam Kỳ	6
20209	Phường Thanh Khê	6
20551	Phường Điện Bàn	6
20557	Phường Điện Bàn Bắc	6
20579	Phường Điện Bàn Đông	6
20458	Xã Avương	6
20308	Xã Bà Nà	6
20710	Xã Bến Giằng	6
20494	Xã Bến Hiên	6
20364	Xã Chiên Đàn	6
20635	Xã Duy Nghĩa	6
20623	Xã Duy Xuyên	6
20587	Xã Gò Nổi	6
20779	Xã Hiệp Đức	6
20515	Xã Hà Nha	6
20332	Xã Hòa Tiến	6
20320	Xã Hòa Vang	6
20443	Xã Hùng Sơn	6
20722	Xã Khâm Đức	6
20704	Xã La Dêê	6
20698	Xã La Êê	6
20875	Xã Lãnh Ngọc	6
20707	Xã Nam Giang	6
20599	Xã Nam Phước	6
20944	Xã Nam Trà My	6
20656	Xã Nông Sơn	6
20965	Xã Núi Thành	6
20392	Xã Phú Ninh	6
20542	Xã Phú Thuận	6
20740	Xã Phước Chánh	6
20728	Xã Phước Hiệp	6
20734	Xã Phước Năng	6
20752	Xã Phước Thành	6
20770	Xã Phước Trà	6
20669	Xã Quế Phước	6
20641	Xã Quế Sơn	6
20662	Xã Quế Sơn Trung	6
20476	Xã Sông Kôn	6
20485	Xã Sông Vàng	6
20857	Xã Sơn Cẩm Hà	6
20984	Xã Tam Anh	6
20992	Xã Tam Hải	6
21004	Xã Tam Mỹ	6
20971	Xã Tam Xuân	6
20611	Xã Thu Bồn	6
20794	Xã Thăng An	6
20791	Xã Thăng Bình	6
20827	Xã Thăng Phú	6
20836	Xã Thăng Trường	6
20848	Xã Thăng Điền	6
20506	Xã Thượng Đức	6
20878	Xã Thạnh Bình	6
20695	Xã Thạnh Mỹ	6
20854	Xã Tiên Phước	6
20929	Xã Trà Giáp	6
20938	Xã Trà Leng	6
20950	Xã Trà Linh	6
20908	Xã Trà Liên	6
20900	Xã Trà My	6
20923	Xã Trà Tân	6
20941	Xã Trà Tập	6
20959	Xã Trà Vân	6
20920	Xã Trà Đốc	6
20434	Xã Tân Hiệp	6
20455	Xã Tây Giang	6
20380	Xã Tây Hồ	6
20767	Xã Việt An	6
20539	Xã Vu Gia	6
20650	Xã Xuân Phú	6
20569	Xã Điện Bàn Tây	6
20467	Xã Đông Giang	6
20500	Xã Đại Lộc	6
20716	Xã Đắc Pring	6
20818	Xã Đồng Dương	6
20977	Xã Đức Phú	6
20333	Đặc khu Hoàng Sa	6
30292	Phường Bình Đức	7
30505	Phường Chi Lăng	7
30316	Phường Châu Đốc	7
30769	Phường Hà Tiên	7
30377	Phường Long Phú	7
30307	Phường Long Xuyên	7
30301	Phường Mỹ Thới	7
30742	Phường Rạch Giá	7
30502	Phường Thới Sơn	7
30376	Phường Tân Châu	7
30766	Phường Tô Châu	7
30520	Phường Tịnh Biên	7
30760	Phường Vĩnh Thông	7
30325	Phường Vĩnh Tế	7
30985	Xã An Biên	7
30589	Xã An Châu	7
30526	Xã An Cư	7
31018	Xã An Minh	7
30337	Xã An Phú	7
30547	Xã Ba Chúc	7
30898	Xã Bình An	7
30826	Xã Bình Giang	7
30607	Xã Bình Hòa	7
30487	Xã Bình Mỹ	7
30823	Xã Bình Sơn	7
30445	Xã Bình Thạnh Đông	7
30403	Xã Châu Phong	7
30463	Xã Châu Phú	7
30880	Xã Châu Thành	7
30628	Xã Chợ Mới	7
30409	Xã Chợ Vàm	7
30580	Xã Cô Tô	7
30643	Xã Cù Lao Giêng	7
30595	Xã Cần Đăng	7
30796	Xã Giang Thành	7
30904	Xã Giồng Riềng	7
30952	Xã Gò Quao	7
30934	Xã Hòa Hưng	7
30430	Xã Hòa Lạc	7
30949	Xã Hòa Thuận	7
30790	Xã Hòa Điền	7
30814	Xã Hòn Nghệ	7
30817	Xã Hòn Đất	7
30341	Xã Khánh Bình	7
30787	Xã Kiên Lương	7
30664	Xã Long Kiến	7
30943	Xã Long Thạnh	7
30631	Xã Long Điền	7
30313	Xã Mỹ Hòa Hưng	7
30838	Xã Mỹ Thuận	7
30469	Xã Mỹ Đức	7
30928	Xã Ngọc Chúc	7
30346	Xã Nhơn Hội	7
30658	Xã Nhơn Mỹ	7
30538	Xã Núi Cấm	7
30436	Xã Phú An	7
30685	Xã Phú Hòa	7
30352	Xã Phú Hữu	7
30421	Xã Phú Lâm	7
30406	Xã Phú Tân	7
30811	Xã Sơn Hải	7
30835	Xã Sơn Kiên	7
30682	Xã Thoại Sơn	7
30910	Xã Thạnh Hưng	7
30886	Xã Thạnh Lộc	7
30481	Xã Thạnh Mỹ Tây	7
30874	Xã Thạnh Đông	7
30781	Xã Tiên Hải	7
30544	Xã Tri Tôn	7
30388	Xã Tân An	7
30850	Xã Tân Hiệp	7
30856	Xã Tân Hội	7
31031	Xã Tân Thạnh	7
30691	Xã Tây Phú	7
30988	Xã Tây Yên	7
31027	Xã U Minh Thượng	7
31042	Xã Vân Khánh	7
30604	Xã Vĩnh An	7
31064	Xã Vĩnh Bình	7
30568	Xã Vĩnh Gia	7
30619	Xã Vĩnh Hanh	7
31012	Xã Vĩnh Hòa	7
30970	Xã Vĩnh Hòa Hưng	7
30367	Xã Vĩnh Hậu	7
31051	Xã Vĩnh Phong	7
31069	Xã Vĩnh Thuận	7
30478	Xã Vĩnh Thạnh Trung	7
30697	Xã Vĩnh Trạch	7
30982	Xã Vĩnh Tuy	7
30385	Xã Vĩnh Xương	7
30793	Xã Vĩnh Điều	7
30688	Xã Óc Eo	7
30577	Xã Ô Lâm	7
31024	Xã Đông Hòa	7
31036	Xã Đông Hưng	7
31006	Xã Đông Thái	7
30958	Xã Định Hòa	7
30709	Xã Định Mỹ	7
31108	Đặc khu Kiên Hải	7
31078	Đặc khu Phú Quốc	7
31105	Đặc khu Thổ Châu	7
7210	Phường Bắc Giang	8
9295	Phường Bồng Lai	8
7525	Phường Chũ	8
7738	Phường Cảnh Thụy	8
9325	Phường Hạp Lĩnh	8
9187	Phường Kinh Bắc	8
9409	Phường Mão Điền	8
9286	Phường Nam Sơn	8
9253	Phường Nhân Hòa	8
9445	Phường Ninh Xá	8
7795	Phường Nếnh	8
9379	Phường Phù Khê	8
9265	Phường Phương Liễu	8
7612	Phường Phượng Sơn	8
9247	Phường Quế Võ	8
9433	Phường Song Liễu	8
9370	Phường Tam Sơn	8
9400	Phường Thuận Thành	8
7696	Phường Tiền Phong	8
9427	Phường Trí Quả	8
9430	Phường Trạm Lộ	8
7682	Phường Tân An	8
7699	Phường Tân Tiến	8
9367	Phường Từ Sơn	8
7774	Phường Tự Lạn	8
7777	Phường Việt Yên	8
7798	Phường Vân Hà	8
9190	Phường Võ Cường	8
9169	Phường Vũ Ninh	8
7681	Phường Yên Dũng	8
7228	Phường Đa Mai	8
9301	Phường Đào Viên	8
9385	Phường Đồng Nguyên	8
7654	Xã An Lạc	8
7537	Xã Biên Sơn	8
7573	Xã Biển Động	8
7462	Xã Bảo Đài	8
7498	Xã Bắc Lũng	8
7294	Xã Bố Hạ	8
9466	Xã Cao Đức	8
9313	Xã Chi Lăng	8
7519	Xã Cẩm Lý	8
7672	Xã Dương Hưu	8
9454	Xã Gia Bình	8
7840	Xã Hiệp Hòa	8
7822	Xã Hoàng Vân	8
7864	Xã Hợp Thịnh	8
7552	Xã Kiên Lao	8
7399	Xã Kép	8
9334	Xã Liên Bão	8
9529	Xã Lâm Thao	8
9496	Xã Lương Tài	8
7375	Xã Lạng Giang	8
7444	Xã Lục Nam	8
7582	Xã Lục Ngạn	8
7492	Xã Lục Sơn	8
7420	Xã Mỹ Thái	8
7603	Xã Nam Dương	8
7486	Xã Nghĩa Phương	8
7351	Xã Ngọc Thiện	8
9475	Xã Nhân Thắng	8
7306	Xã Nhã Nam	8
9292	Xã Phù Lãng	8
7330	Xã Phúc Hòa	8
9349	Xã Phật Tích	8
7333	Xã Quang Trung	8
7534	Xã Sa Lý	8
7543	Xã Sơn Hải	8
7615	Xã Sơn Động	8
9202	Xã Tam Giang	8
7264	Xã Tam Tiến	8
9208	Xã Tam Đa	8
9319	Xã Tiên Du	8
7381	Xã Tiên Lục	8
9523	Xã Trung Chính	8
9499	Xã Trung Kênh	8
7489	Xã Trường Sơn	8
7663	Xã Tuấn Đạo	8
9343	Xã Tân Chi	8
7432	Xã Tân Dĩnh	8
7531	Xã Tân Sơn	8
7339	Xã Tân Yên	8
7616	Xã Tây Yên Tử	8
7621	Xã Vân Sơn	8
9238	Xã Văn Môn	8
7870	Xã Xuân Cẩm	8
7246	Xã Xuân Lương	8
9193	Xã Yên Phong	8
7288	Xã Yên Thế	8
9205	Xã Yên Trung	8
7642	Xã Yên Định	8
7594	Xã Đèo Gia	8
9487	Xã Đông Cứu	8
7450	Xã Đông Phú	8
9469	Xã Đại Lai	8
7627	Xã Đại Sơn	8
9340	Xã Đại Đồng	8
7282	Xã Đồng Kỳ	8
7735	Xã Đồng Việt	8
1279	Phường Nùng Trí Cao	9
1273	Phường Thục Phán	9
1288	Phường Tân Giang	9
1708	Xã Bạch Đằng	9
1290	Xã Bảo Lâm	9
1321	Xã Bảo Lạc	9
1636	Xã Bế Văn Đàn	9
1738	Xã Ca Thành	9
1789	Xã Canh Tân	9
1327	Xã Cô Ba	9
1366	Xã Cần Yên	9
1324	Xã Cốc Pàng	9
1354	Xã Huy Giáp	9
1438	Xã Hà Quảng	9
1654	Xã Hòa An	9
1351	Xã Hưng Đạo	9
1558	Xã Hạ Lang	9
1618	Xã Hạnh Phúc	9
1336	Xã Khánh Xuân	9
1792	Xã Kim Đồng	9
1294	Xã Lý Bôn	9
1537	Xã Lý Quốc	9
1393	Xã Lũng Nặm	9
1795	Xã Minh Khai	9
1747	Xã Minh Tâm	9
1297	Xã Nam Quang	9
1660	Xã Nam Tuấn	9
1726	Xã Nguyên Bình	9
1699	Xã Nguyễn Huệ	9
1768	Xã Phan Thanh	9
1648	Xã Phục Hòa	9
1456	Xã Quang Hán	9
1552	Xã Quang Long	9
1465	Xã Quang Trung	9
1304	Xã Quảng Lâm	9
1576	Xã Quảng Uyên	9
1360	Xã Sơn Lộ	9
1774	Xã Tam Kim	9
1387	Xã Thanh Long	9
1777	Xã Thành Công	9
1363	Xã Thông Nông	9
1807	Xã Thạch An	9
1447	Xã Trà Lĩnh	9
1477	Xã Trùng Khánh	9
1392	Xã Trường Hà	9
1729	Xã Tĩnh Túc	9
1414	Xã Tổng Cọt	9
1561	Xã Vinh Quý	9
1339	Xã Xuân Trường	9
1318	Xã Yên Thổ	9
1525	Xã Đoài Dương	9
1501	Xã Đàm Thủy	9
1489	Xã Đình Phong	9
1786	Xã Đông Khê	9
1594	Xã Độc Lập	9
1822	Xã Đức Long	9
32002	Phường An Xuyên	10
31825	Phường Bạc Liêu	10
31942	Phường Giá Rai	10
31840	Phường Hiệp Thành	10
32041	Phường Hòa Thành	10
31951	Phường Láng Tròn	10
21868	Xã Hội Sơn	11
32014	Phường Lý Văn Lâm	10
32025	Phường Tân Thành	10
31834	Phường Vĩnh Trạch	10
31988	Xã An Trạch	10
32069	Xã Biển Bạch	10
31894	Xã Châu Thới	10
32128	Xã Cái Nước	10
32212	Xã Cái Đôi Vàm	10
31972	Xã Gành Hào	10
31891	Xã Hòa Bình	10
31906	Xã Hưng Hội	10
32140	Xã Hưng Mỹ	10
32092	Xã Hồ Thị Kỷ	10
31843	Xã Hồng Dân	10
32059	Xã Khánh An	10
32110	Xã Khánh Bình	10
32119	Xã Khánh Hưng	10
32062	Xã Khánh Lâm	10
31985	Xã Long Điền	10
32134	Xã Lương Thế Trân	10
32044	Xã Nguyễn Phích	10
32227	Xã Nguyễn Việt Khái	10
31849	Xã Ninh Quới	10
31864	Xã Ninh Thạnh Lợi	10
32191	Xã Năm Căn	10
32244	Xã Phan Ngọc Hiển	10
31885	Xã Phong Hiệp	10
31957	Xã Phong Thạnh	10
32214	Xã Phú Mỹ	10
32218	Xã Phú Tân	10
31867	Xã Phước Long	10
32182	Xã Quách Phẩm	10
32098	Xã Sông Đốc	10
32206	Xã Tam Giang	10
32185	Xã Thanh Tùng	10
32065	Xã Thới Bình	10
32071	Xã Trí Phải	10
32161	Xã Trần Phán	10
32095	Xã Trần Văn Thời	10
32137	Xã Tân Hưng	10
32083	Xã Tân Lộc	10
32167	Xã Tân Thuận	10
32188	Xã Tân Tiến	10
32236	Xã Tân Ân	10
32155	Xã Tạ An Khương	10
32047	Xã U Minh	10
31927	Xã Vĩnh Hậu	10
31858	Xã Vĩnh Lộc	10
31900	Xã Vĩnh Lợi	10
31918	Xã Vĩnh Mỹ	10
31876	Xã Vĩnh Phước	10
31882	Xã Vĩnh Thanh	10
32104	Xã Đá Bạc	10
31975	Xã Đông Hải	10
32248	Xã Đất Mũi	10
32201	Xã Đất Mới	10
32152	Xã Đầm Dơi	10
31993	Xã Định Thành	10
23614	Phường An Bình	11
23617	Phường An Khê	11
21910	Phường An Nhơn	11
21925	Phường An Nhơn Bắc	11
21943	Phường An Nhơn Nam	11
21934	Phường An Nhơn Đông	11
23602	Phường An Phú	11
24044	Phường Ayun Pa	11
21907	Phường Bình Định	11
21640	Phường Bồng Sơn	11
23563	Phường Diên Hồng	11
21664	Phường Hoài Nhơn	11
21655	Phường Hoài Nhơn Bắc	11
21673	Phường Hoài Nhơn Nam	11
21661	Phường Hoài Nhơn Tây	11
21670	Phường Hoài Nhơn Đông	11
23586	Phường Hội Phú	11
23575	Phường Pleiku	11
21583	Phường Quy Nhơn	11
21553	Phường Quy Nhơn Bắc	11
21592	Phường Quy Nhơn Nam	11
21589	Phường Quy Nhơn Tây	11
21601	Phường Quy Nhơn Đông	11
21637	Phường Tam Quan	11
23584	Phường Thống Nhất	11
23954	Xã Al Bá	11
21628	Xã An Hòa	11
21609	Xã An Lão	11
21769	Xã An Lương	11
21940	Xã An Nhơn Tây	11
21622	Xã An Toàn	11
21616	Xã An Vinh	11
23798	Xã Ayun	11
23590	Xã Biển Hồ	11
23896	Xã Bàu Cạn	11
21829	Xã Bình An	11
21733	Xã Bình Dương	11
21817	Xã Bình Hiệp	11
21820	Xã Bình Khê	11
21835	Xã Bình Phú	11
23947	Xã Bờ Ngoong	11
21997	Xã Canh Liên	11
22006	Xã Canh Vinh	11
23851	Xã Chơ Long	11
24049	Xã Chư A Thai	11
23830	Xã Chư Krey	11
23887	Xã Chư Prông	11
23722	Xã Chư Păh	11
23942	Xã Chư Pưh	11
23941	Xã Chư Sê	11
21880	Xã Cát Tiến	11
23629	Xã Cửu An	11
23611	Xã Gào	11
21688	Xã Hoài Ân	11
23799	Xã Hra	11
21871	Xã Hòa Hội	11
23911	Xã Ia Boòng	11
23710	Xã Ia Băng	11
23788	Xã Ia Chia	11
23872	Xã Ia Dom	11
24100	Xã Ia Dreh	11
23869	Xã Ia Dơk	11
23764	Xã Ia Grai	11
24061	Xã Ia Hiao	11
23767	Xã Ia Hrung	11
23971	Xã Ia Hrú	11
23728	Xã Ia Khươl	11
23977	Xã Ia Ko	11
23776	Xã Ia Krái	11
23866	Xã Ia Krêl	11
23986	Xã Ia Le	11
23734	Xã Ia Ly	11
23935	Xã Ia Lâu	11
23938	Xã Ia Mơ	11
23884	Xã Ia Nan	11
23782	Xã Ia O	11
24022	Xã Ia Pa	11
23749	Xã Ia Phí	11
23926	Xã Ia Pia	11
23881	Xã Ia Pnôn	11
23917	Xã Ia Púch	11
24065	Xã Ia Rbol	11
24112	Xã Ia Rsai	11
24073	Xã Ia Sao	11
24028	Xã Ia Tul	11
23908	Xã Ia Tôr	11
23714	Xã KDang	11
23638	Xã Kbang	11
21727	Xã Kim Sơn	11
23818	Xã Kon Chiêng	11
23701	Xã Kon Gang	11
23650	Xã Krong	11
23674	Xã Kông Bơ La	11
23824	Xã Kông Chro	11
23812	Xã Lơ Pang	11
23794	Xã Mang Yang	11
21901	Xã Ngô Mây	11
21607	Xã Nhơn Châu	11
21853	Xã Phù Cát	11
21730	Xã Phù Mỹ	11
21739	Xã Phù Mỹ Bắc	11
21775	Xã Phù Mỹ Nam	11
21757	Xã Phù Mỹ Tây	11
21751	Xã Phù Mỹ Đông	11
24043	Xã Phú Thiện	11
24076	Xã Phú Túc	11
24013	Xã Pờ Tó	11
23839	Xã SRó	11
23647	Xã Sơn Lang	11
21952	Xã Tuy Phước	11
21964	Xã Tuy Phước Bắc	11
21985	Xã Tuy Phước Tây	11
21970	Xã Tuy Phước Đông	11
21808	Xã Tây Sơn	11
23668	Xã Tơ Tung	11
24109	Xã Uar	11
21994	Xã Vân Canh	11
21805	Xã Vĩnh Quang	11
21787	Xã Vĩnh Sơn	11
21786	Xã Vĩnh Thạnh	11
21796	Xã Vĩnh Thịnh	11
21703	Xã Vạn Đức	11
21892	Xã Xuân An	11
24007	Xã Ya Hội	11
23833	Xã Ya Ma	11
21697	Xã Ân Hảo	11
21715	Xã Ân Tường	11
23995	Xã Đak Pơ	11
23644	Xã Đak Rong	11
23683	Xã Đak Sơmei	11
23677	Xã Đak Đoa	11
23842	Xã Đăk Song	11
21859	Xã Đề Gi	11
23857	Xã Đức Cơ	11
18115	Phường Bắc Hồng Lĩnh	12
18832	Phường Hoành Sơn	12
18652	Phường Hà Huy Tập	12
18781	Phường Hải Ninh	12
18118	Phường Nam Hồng Lĩnh	12
18754	Phường Sông Trí	12
18073	Phường Thành Sen	12
18100	Phường Trần Phú	12
18823	Phường Vũng Áng	12
18406	Xã Can Lộc	12
18685	Xã Cẩm Bình	12
18739	Xã Cẩm Duệ	12
18736	Xã Cẩm Hưng	12
18748	Xã Cẩm Lạc	12
18742	Xã Cẩm Trung	12
18673	Xã Cẩm Xuyên	12
18394	Xã Cổ Đạm	12
18466	Xã Gia Hanh	12
18502	Xã Hà Linh	12
18523	Xã Hương Bình	12
18496	Xã Hương Khê	12
18532	Xã Hương Phố	12
18133	Xã Hương Sơn	12
18544	Xã Hương Xuân	12
18550	Xã Hương Đô	12
18409	Xã Hồng Lộc	12
18223	Xã Kim Hoa	12
18775	Xã Kỳ Anh	12
18814	Xã Kỳ Hoa	12
18790	Xã Kỳ Khang	12
18838	Xã Kỳ Lạc	12
18844	Xã Kỳ Thượng	12
18787	Xã Kỳ Văn	12
18766	Xã Kỳ Xuân	12
18568	Xã Lộc Hà	12
18322	Xã Mai Hoa	12
18583	Xã Mai Phụ	12
18352	Xã Nghi Xuân	12
18547	Xã Phúc Trạch	12
18184	Xã Sơn Giang	12
18160	Xã Sơn Hồng	12
18196	Xã Sơn Kim 1	12
18199	Xã Sơn Kim 2	12
18163	Xã Sơn Tiến	12
18172	Xã Sơn Tây	12
18676	Xã Thiên Cầm	12
18328	Xã Thượng Đức	12
18562	Xã Thạch Hà	12
18604	Xã Thạch Khê	12
18628	Xã Thạch Lạc	12
18667	Xã Thạch Xuân	12
18373	Xã Tiên Điền	12
18634	Xã Toàn Lưu	12
18436	Xã Trường Lưu	12
18418	Xã Tùng Lộc	12
18202	Xã Tứ Mỹ	12
18601	Xã Việt Xuyên	12
18313	Xã Vũ Quang	12
18481	Xã Xuân Lộc	12
18682	Xã Yên Hòa	12
18364	Xã Đan Hải	12
18586	Xã Đông Kinh	12
18484	Xã Đồng Lộc	12
18619	Xã Đồng Tiến	12
18244	Xã Đức Minh	12
18262	Xã Đức Quang	12
18277	Xã Đức Thịnh	12
18229	Xã Đức Thọ	12
18304	Xã Đức Đồng	12
11980	Phường Hồng Châu	13
12103	Phường Mỹ Hào	13
11953	Phường Phố Hiến	13
11983	Phường Sơn Nam	13
13225	Phường Thái Bình	13
12127	Phường Thượng Hồng	13
12817	Phường Trà Lý	13
12452	Phường Trần Hưng Đạo	13
12454	Phường Trần Lãm	13
12466	Phường Vũ Phúc	13
12133	Phường Đường Hào	13
12499	Xã A Sào	13
13096	Xã Bình Nguyên	13
13183	Xã Bình Thanh	13
13186	Xã Bình Định	13
12916	Xã Bắc Thái Ninh	13
12859	Xã Bắc Thụy Anh	13
12700	Xã Bắc Tiên Hưng	13
12694	Xã Bắc Đông Hưng	13
12745	Xã Bắc Đông Quan	13
12247	Xã Châu Ninh	13
12271	Xã Chí Minh	13
12619	Xã Diên Hà	13
12322	Xã Hiệp Cường	13
12070	Xã Hoàn Long	13
12337	Xã Hoàng Hoa Thám	13
12586	Xã Hưng Hà	13
13066	Xã Hưng Phú	13
12685	Xã Hồng Minh	13
12196	Xã Hồng Quang	13
13159	Xã Hồng Vũ	13
12205	Xã Khoái Châu	13
13075	Xã Kiến Xương	13
12613	Xã Long Hưng	13
13120	Xã Lê Lợi	13
12676	Xã Lê Quý Đôn	13
12280	Xã Lương Bằng	13
11992	Xã Lạc Đạo	13
12511	Xã Minh Thọ	13
12049	Xã Mễ Sở	13
13057	Xã Nam Cường	13
12961	Xã Nam Thái Ninh	13
12904	Xã Nam Thụy Anh	13
12763	Xã Nam Tiên Hưng	13
13063	Xã Nam Tiền Hải	13
12775	Xã Nam Đông Hưng	13
12286	Xã Nghĩa Dân	13
12031	Xã Nghĩa Trụ	13
12532	Xã Nguyễn Du	13
12184	Xã Nguyễn Trãi	13
12064	Xã Nguyễn Văn Linh	13
12517	Xã Ngọc Lâm	13
12595	Xã Ngự Thiên	13
12004	Xã Như Quỳnh	13
12148	Xã Phạm Ngũ Lão	13
12523	Xã Phụ Dực	13
12025	Xã Phụng Công	13
12391	Xã Quang Hưng	13
13132	Xã Quang Lịch	13
12577	Xã Quỳnh An	13
12472	Xã Quỳnh Phụ	13
12922	Xã Thái Ninh	13
12826	Xã Thái Thụy	13
13222	Xã Thư Trì	13
13264	Xã Thư Vũ	13
12631	Xã Thần Khê	13
12865	Xã Thụy Anh	13
12361	Xã Tiên Hoa	13
12754	Xã Tiên Hưng	13
12634	Xã Tiên La	13
12364	Xã Tiên Lữ	13
12424	Xã Tiên Tiến	13
12970	Xã Tiền Hải	13
12223	Xã Triệu Việt Vương	13
13093	Xã Trà Giang	13
11977	Xã Tân Hưng	13
13246	Xã Tân Thuận	13
12583	Xã Tân Tiến	13
12919	Xã Tây Thái Ninh	13
12850	Xã Tây Thụy Anh	13
13039	Xã Tây Tiền Hải	13
12427	Xã Tống Trân	13
12238	Xã Việt Tiến	13
12091	Xã Việt Yên	13
12019	Xã Văn Giang	13
13141	Xã Vũ Quý	13
13192	Xã Vũ Thư	13
13279	Xã Vũ Tiên	13
13219	Xã Vạn Xuân	13
12166	Xã Xuân Trúc	13
12073	Xã Yên Mỹ	13
13021	Xã Ái Quốc	13
12142	Xã Ân Thi	13
12406	Xã Đoàn Đào	13
12688	Xã Đông Hưng	13
12793	Xã Đông Quan	13
12943	Xã Đông Thái Ninh	13
12862	Xã Đông Thụy Anh	13
12736	Xã Đông Tiên Hưng	13
12988	Xã Đông Tiền Hải	13
11995	Xã Đại Đồng	13
12526	Xã Đồng Bằng	13
13003	Xã Đồng Châu	13
12313	Xã Đức Hợp	13
22423	Phường Ba Ngòi	14
22741	Phường Bảo An	14
22411	Phường Bắc Cam Ranh	14
22333	Phường Bắc Nha Trang	14
22432	Phường Cam Linh	14
22420	Phường Cam Ranh	14
22591	Phường Hòa Thắng	14
22402	Phường Nam Nha Trang	14
22366	Phường Nha Trang	14
22834	Phường Ninh Chử	14
22528	Phường Ninh Hòa	14
22759	Phường Phan Rang	14
22390	Phường Tây Nha Trang	14
22738	Phường Đô Vinh	14
22780	Phường Đông Hải	14
22561	Phường Đông Ninh Hòa	14
22828	Xã Anh Dũng	14
22795	Xã Bác Ái	14
22786	Xã Bác Ái Tây	14
22801	Xã Bác Ái Đông	14
22615	Xã Bắc Khánh Vĩnh	14
22546	Xã Bắc Ninh Hòa	14
22465	Xã Cam An	14
22435	Xã Cam Hiệp	14
22453	Xã Cam Lâm	14
22909	Xã Cà Ná	14
22840	Xã Công Hải	14
22651	Xã Diên Khánh	14
22660	Xã Diên Lâm	14
22678	Xã Diên Lạc	14
22672	Xã Diên Thọ	14
22657	Xã Diên Điền	14
22558	Xã Hòa Trí	14
22714	Xã Khánh Sơn	14
22609	Xã Khánh Vĩnh	14
22813	Xã Lâm Sơn	14
22822	Xã Mỹ Sơn	14
22480	Xã Nam Cam Ranh	14
22648	Xã Nam Khánh Vĩnh	14
22597	Xã Nam Ninh Hòa	14
22852	Xã Ninh Hải	14
22870	Xã Ninh Phước	14
22810	Xã Ninh Sơn	14
22888	Xã Phước Dinh	14
22900	Xã Phước Hà	14
22873	Xã Phước Hậu	14
22891	Xã Phước Hữu	14
22708	Xã Suối Dầu	14
22702	Xã Suối Hiệp	14
22849	Xã Thuận Bắc	14
22897	Xã Thuận Nam	14
22612	Xã Trung Khánh Vĩnh	14
22498	Xã Tu Bông	14
22576	Xã Tân Định	14
22720	Xã Tây Khánh Sơn	14
22624	Xã Tây Khánh Vĩnh	14
22552	Xã Tây Ninh Hòa	14
22846	Xã Vĩnh Hải	14
22525	Xã Vạn Hưng	14
22489	Xã Vạn Ninh	14
22516	Xã Vạn Thắng	14
22861	Xã Xuân Hải	14
22732	Xã Đông Khánh Sơn	14
22504	Xã Đại Lãnh	14
22736	Đặc khu Trường Sa	14
3408	Phường Tân Phong	15
3388	Phường Đoàn Kết	15
3466	Xã Bum Nưa	15
3433	Xã Bum Tở	15
3390	Xã Bình Lư	15
3424	Xã Bản Bo	15
3571	Xã Dào San	15
3460	Xã Hua Bum	15
3508	Xã Hồng Thu	15
3640	Xã Khoen On	15
3430	Xã Khun Há	15
3583	Xã Khổng Lào	15
3487	Xã Lê Lợi	15
3451	Xã Mù Cả	15
3601	Xã Mường Khoa	15
3637	Xã Mường Kim	15
3472	Xã Mường Mô	15
3618	Xã Mường Than	15
3445	Xã Mường Tè	15
3544	Xã Nậm Cuổi	15
3434	Xã Nậm Hàng	15
3538	Xã Nậm Mạ	15
3613	Xã Nậm Sỏ	15
3517	Xã Nậm Tăm	15
3503	Xã Pa Tần	15
3442	Xã Pa Ủ	15
3549	Xã Phong Thổ	15
3532	Xã Pu Sam Cáp	15
3616	Xã Pắc Ta	15
3394	Xã Sin Suối Hồ	15
3562	Xã Sì Lở Lầu	15
3478	Xã Sìn Hồ	15
3595	Xã Than Uyên	15
3439	Xã Thu Lũm	15
3463	Xã Tà Tổng	15
3598	Xã Tân Uyên	15
3405	Xã Tả Lèng	15
3529	Xã Tủa Sín Chải	15
2671	Phường Cam Đường	16
4681	Phường Cầu Thia	16
2647	Phường Lào Cai	16
4273	Phường Nam Cường	16
4288	Phường Nghĩa Lộ	16
3006	Phường Sa Pa	16
4663	Phường Trung Tâm	16
4279	Phường Văn Phú	16
4252	Phường Yên Bái	16
4543	Phường Âu Lâu	16
2686	Xã A Mú Sung	16
2683	Xã Bát Xát	16
3046	Xã Bản Hồ	16
2869	Xã Bản Liền	16
2788	Xã Bản Lầu	16
2725	Xã Bản Xèo	16
2989	Xã Bảo Hà	16
2890	Xã Bảo Nhai	16
2905	Xã Bảo Thắng	16
2947	Xã Bảo Yên	16
4750	Xã Bảo Ái	16
2839	Xã Bắc Hà	16
2782	Xã Cao Sơn	16
3091	Xã Chiềng Ken	16
4387	Xã Châu Quế	16
4699	Xã Chấn Thịnh	16
4489	Xã Chế Tạo	16
4693	Xã Cát Thịnh	16
4726	Xã Cảm Nhân	16
2896	Xã Cốc Lầu	16
2746	Xã Cốc San	16
3106	Xã Dương Quỳ	16
2707	Xã Dền Sáng	16
4636	Xã Gia Hội	16
2923	Xã Gia Phú	16
4576	Xã Hưng Khánh	16
4585	Xã Hạnh Phúc	16
2680	Xã Hợp Thành	16
4465	Xã Khao Mang	16
4342	Xã Khánh Hòa	16
3103	Xã Khánh Yên	16
4474	Xã Lao Chải	16
4660	Xã Liên Sơn	16
4381	Xã Lâm Giang	16
4309	Xã Lâm Thượng	16
2848	Xã Lùng Phình	16
4537	Xã Lương Thịnh	16
4303	Xã Lục Yên	16
3121	Xã Minh Lương	16
4456	Xã Mù Cang Chải	16
3043	Xã Mường Bo	16
2728	Xã Mường Hum	16
2761	Xã Mường Khương	16
4345	Xã Mường Lai	16
4375	Xã Mậu A	16
4450	Xã Mỏ Vàng	16
4711	Xã Nghĩa Tâm	16
2953	Xã Nghĩa Đô	16
3004	Xã Ngũ Chỉ Sơn	16
3076	Xã Nậm Chày	16
4462	Xã Nậm Có	16
3085	Xã Nậm Xé	16
2752	Xã Pha Long	16
4402	Xã Phong Dụ Hạ	16
4423	Xã Phong Dụ Thượng	16
2902	Xã Phong Hải	16
4609	Xã Phình Hồ	16
2998	Xã Phúc Khánh	16
4363	Xã Phúc Lợi	16
4492	Xã Púng Luông	16
4531	Xã Quy Mông	16
2809	Xã Si Ma Cai	16
2824	Xã Sín Chéng	16
4651	Xã Sơn Lương	16
4717	Xã Thác Bà	16
4705	Xã Thượng Bằng La	16
2968	Xã Thượng Hà	16
4606	Xã Trạm Tấu	16
4498	Xã Trấn Yên	16
2695	Xã Trịnh Tường	16
4603	Xã Tà Xi Láng	16
4429	Xã Tân Hợp	16
4336	Xã Tân Lĩnh	16
4630	Xã Tú Lệ	16
2842	Xã Tả Củ Tỷ	16
3013	Xã Tả Phìn	16
3037	Xã Tả Van	16
2908	Xã Tằng Loỏng	16
4564	Xã Việt Hồng	16
3061	Xã Võ Lao	16
3082	Xã Văn Bàn	16
4672	Xã Văn Chấn	16
2962	Xã Xuân Hòa	16
2926	Xã Xuân Quang	16
4441	Xã Xuân Ái	16
2701	Xã Y Tý	16
4714	Xã Yên Bình	16
4744	Xã Yên Thành	16
4399	Xã Đông Cuông	16
24823	Phường 1 Bảo Lộc	17
24820	Phường 2 Bảo Lộc	17
24841	Phường 3 Bảo Lộc	17
24829	Phường B'Lao	17
22960	Phường Bình Thuận	17
24611	Phường Bắc Gia Nghĩa	17
24787	Phường Cam Ly - Đà Lạt	17
22933	Phường Hàm Thắng	17
23235	Phường La Gi	17
24846	Phường Lang Biang - Đà Lạt	17
24778	Phường Lâm Viên - Đà Lạt	17
22918	Phường Mũi Né	17
24615	Phường Nam Gia Nghĩa	17
22945	Phường Phan Thiết	17
22924	Phường Phú Thủy	17
23231	Phường Phước Hội	17
22954	Phường Tiến Thành	17
24781	Phường Xuân Hương - Đà Lạt	17
24805	Phường Xuân Trường - Đà Lạt	17
24617	Phường Đông Gia Nghĩa	17
25054	Xã Bảo Lâm 1	17
25084	Xã Bảo Lâm 2	17
25093	Xã Bảo Lâm 3	17
25063	Xã Bảo Lâm 4	17
25057	Xã Bảo Lâm 5	17
25018	Xã Bảo Thuận	17
23005	Xã Bắc Bình	17
23152	Xã Bắc Ruộng	17
25159	Xã Cát Tiên	17
25180	Xã Cát Tiên 2	17
25162	Xã Cát Tiên 3	17
24640	Xã Cư Jút	17
24934	Xã D'Ran	17
25000	Xã Di Linh	17
25015	Xã Gia Hiệp	17
24967	Xã Hiệp Thạnh	17
23194	Xã Hoài Đức	17
23128	Xã Hàm Kiệm	17
23095	Xã Hàm Liêm	17
23059	Xã Hàm Thuận	17
23089	Xã Hàm Thuận Bắc	17
23110	Xã Hàm Thuận Nam	17
23122	Xã Hàm Thạnh	17
23236	Xã Hàm Tân	17
25042	Xã Hòa Bắc	17
25036	Xã Hòa Ninh	17
23053	Xã Hòa Thắng	17
23020	Xã Hải Ninh	17
23086	Xã Hồng Sơn	17
23041	Xã Hồng Thái	17
24943	Xã Ka Đô	17
24733	Xã Kiến Đức	17
24688	Xã Krông Nô	17
23065	Xã La Dạ	17
22969	Xã Liên Hương	17
23032	Xã Lương Sơn	17
24848	Xã Lạc Dương	17
24868	Xã Nam Ban Lâm Hà	17
24649	Xã Nam Dong	17
24883	Xã Nam Hà Lâm Hà	17
23200	Xã Nam Thành	17
24697	Xã Nam Đà	17
23158	Xã Nghị Đức	17
24751	Xã Nhân Cơ	17
24985	Xã Ninh Gia	17
24703	Xã Nâm Nung	17
22972	Xã Phan Rí Cửa	17
23008	Xã Phan Sơn	17
24895	Xã Phú Sơn Lâm Hà	17
24907	Xã Phúc Thọ Lâm Hà	17
24620	Xã Quảng Hòa	17
24631	Xã Quảng Khê	17
24955	Xã Quảng Lập	17
24712	Xã Quảng Phú	17
24616	Xã Quảng Sơn	17
24736	Xã Quảng Trực	17
24748	Xã Quảng Tân	17
24760	Xã Quảng Tín	17
23188	Xã Suối Kiết	17
23023	Xã Sông Lũy	17
23266	Xã Sơn Mỹ	17
25051	Xã Sơn Điền	17
24682	Xã Thuận An	17
24722	Xã Thuận Hạnh	17
23227	Xã Trà Tân	17
24730	Xã Trường Xuân	17
22978	Xã Tuy Phong	17
24739	Xã Tuy Đức	17
22963	Xã Tuyên Quang	17
24991	Xã Tà Hine	17
24988	Xã Tà Năng	17
24637	Xã Tà Đùng	17
23149	Xã Tánh Linh	17
24916	Xã Tân Hà Lâm Hà	17
23246	Xã Tân Hải	17
24976	Xã Tân Hội	17
23134	Xã Tân Lập	17
23230	Xã Tân Minh	17
23143	Xã Tân Thành	17
22981	Xã Vĩnh Hảo	17
24886	Xã Đam Rông 1	17
24877	Xã Đam Rông 2	17
24875	Xã Đam Rông 3	17
24853	Xã Đam Rông 4	17
25007	Xã Đinh Trang Thượng	17
24871	Xã Đinh Văn Lâm Hà	17
23074	Xã Đông Giang	17
24931	Xã Đơn Dương	17
25099	Xã Đạ Huoai	17
25105	Xã Đạ Huoai 2	17
25114	Xã Đạ Huoai 3	17
25126	Xã Đạ Tẻh	17
25138	Xã Đạ Tẻh 2	17
25135	Xã Đạ Tẻh 3	17
24670	Xã Đắk Mil	17
24718	Xã Đắk Song	17
24678	Xã Đắk Sắk	17
24646	Xã Đắk Wil	17
23173	Xã Đồng Kho	17
24717	Xã Đức An	17
23191	Xã Đức Linh	17
24664	Xã Đức Lập	17
24958	Xã Đức Trọng	17
23272	Đặc khu Phú Quý	17
6187	Phường Kỳ Lừa	18
5983	Phường Lương Văn Tri	18
5986	Phường Tam Thanh	18
5977	Phường Đông Kinh	18
6196	Xã Ba Sơn	18
6112	Xã Bình Gia	18
6325	Xã Bắc Sơn	18
6475	Xã Bằng Mạc	18
6427	Xã Cai Kinh	18
6211	Xã Cao Lộc	18
6463	Xã Chi Lăng	18
6481	Xã Chiến Thắng	18
6637	Xã Châu Sơn	18
6220	Xã Công Sơn	18
6073	Xã Hoa Thám	18
6172	Xã Hoàng Văn Thụ	18
6349	Xã Hưng Vũ	18
6079	Xã Hồng Phong	18
6151	Xã Hội Hoan	18
6400	Xã Hữu Liên	18
6385	Xã Hữu Lũng	18
6565	Xã Khuất Xá	18
6037	Xã Kháng Chiến	18
6286	Xã Khánh Khê	18
6625	Xã Kiên Mộc	18
6529	Xã Lộc Bình	18
6601	Xã Lợi Bác	18
6541	Xã Mẫu Sơn	18
6526	Xã Na Dương	18
6124	Xã Na Sầm	18
6496	Xã Nhân Lý	18
6376	Xã Nhất Hòa	18
6517	Xã Quan Sơn	18
6076	Xã Quý Hòa	18
6004	Xã Quốc Khánh	18
6058	Xã Quốc Việt	18
6085	Xã Thiện Hòa	18
6103	Xã Thiện Long	18
6091	Xã Thiện Thuật	18
6436	Xã Thiện Tân	18
6616	Xã Thái Bình	18
6040	Xã Thất Khê	18
6577	Xã Thống Nhất	18
6148	Xã Thụy Hùng	18
6313	Xã Tri Lễ	18
6046	Xã Tràng Định	18
6457	Xã Tuấn Sơn	18
6445	Xã Tân Thành	18
6019	Xã Tân Tiến	18
6337	Xã Tân Tri	18
6115	Xã Tân Văn	18
6316	Xã Tân Đoàn	18
6415	Xã Vân Nham	18
6154	Xã Văn Lãng	18
6253	Xã Văn Quan	18
6367	Xã Vũ Lăng	18
6364	Xã Vũ Lễ	18
6505	Xã Vạn Linh	18
6607	Xã Xuân Dương	18
6391	Xã Yên Bình	18
6298	Xã Yên Phúc	18
6280	Xã Điềm He	18
6001	Xã Đoàn Kết	18
6613	Xã Đình Lập	18
6184	Xã Đồng Đăng	18
16732	Phường Cửa Lò	19
17110	Phường Hoàng Mai	19
17125	Phường Quỳnh Mai	19
16681	Phường Thành Vinh	19
16939	Phường Thái Hòa	19
16690	Phường Trường Vinh	19
17128	Phường Tân Mai	19
17011	Phường Tây Hiếu	19
17920	Phường Vinh Hưng	19
16708	Phường Vinh Lộc	19
16702	Phường Vinh Phú	19
17479	Xã An Châu	19
17329	Xã Anh Sơn	19
17365	Xã Anh Sơn Đông	19
17230	Xã Bình Chuẩn	19
17515	Xã Bình Minh	19
17818	Xã Bích Hào	19
17707	Xã Bạch Hà	19
17623	Xã Bạch Ngọc	19
16819	Xã Bắc Lý	19
17242	Xã Cam Phục	19
16855	Xã Chiêu Lưu	19
16804	Xã Châu Bình	19
17044	Xã Châu Hồng	19
17248	Xã Châu Khê	19
17056	Xã Châu Lộc	19
16792	Xã Châu Tiến	19
17254	Xã Con Cuông	19
17728	Xã Cát Ngạn	19
17464	Xã Diễn Châu	19
17524	Xã Giai Lạc	19
17278	Xã Giai Xuân	19
17770	Xã Hoa Quân	19
16828	Xã Huồi Tụ	19
16801	Xã Hùng Chân	19
17395	Xã Hùng Châu	19
18001	Xã Hưng Nguyên	19
18028	Xã Hưng Nguyên Nam	19
17722	Xã Hạnh Lâm	19
17419	Xã Hải Châu	19
17833	Xã Hải Lộc	19
17605	Xã Hợp Minh	19
16885	Xã Hữu Khuông	19
16849	Xã Hữu Kiệm	19
16822	Xã Keng Đu	19
17791	Xã Kim Bảng	19
17971	Xã Kim Liên	19
18040	Xã Lam Thành	19
17641	Xã Lương Sơn	19
16906	Xã Lượng Minh	19
17476	Xã Minh Châu	19
17071	Xã Minh Hợp	19
17263	Xã Môn Sơn	19
17089	Xã Mường Chọng	19
17077	Xã Mường Ham	19
16831	Xã Mường Lống	19
16774	Xã Mường Quàng	19
16858	Xã Mường Típ	19
16813	Xã Mường Xén	19
17239	Xã Mậu Thạch	19
16816	Xã Mỹ Lý	19
16834	Xã Na Loi	19
16870	Xã Na Ngoi	19
17935	Xã Nam Đàn	19
16903	Xã Nga My	19
17827	Xã Nghi Lộc	19
17326	Xã Nghĩa Hành	19
16972	Xã Nghĩa Hưng	19
17032	Xã Nghĩa Khánh	19
16951	Xã Nghĩa Lâm	19
17029	Xã Nghĩa Lộc	19
16975	Xã Nghĩa Mai	19
16969	Xã Nghĩa Thọ	19
16941	Xã Nghĩa Đàn	19
17284	Xã Nghĩa Đồng	19
17344	Xã Nhân Hòa	19
16882	Xã Nhôn Mai	19
16837	Xã Nậm Cắn	19
17857	Xã Phúc Lộc	19
17569	Xã Quan Thành	19
17521	Xã Quang Đồng	19
17443	Xã Quảng Châu	19
16738	Xã Quế Phong	19
16777	Xã Quỳ Châu	19
17035	Xã Quỳ Hợp	19
17176	Xã Quỳnh Anh	19
17179	Xã Quỳnh Lưu	19
17212	Xã Quỳnh Phú	19
17170	Xã Quỳnh Sơn	19
17149	Xã Quỳnh Tam	19
17224	Xã Quỳnh Thắng	19
17143	Xã Quỳnh Văn	19
17759	Xã Sơn Lâm	19
17059	Xã Tam Hợp	19
16933	Xã Tam Quang	19
16936	Xã Tam Thái	19
17743	Xã Tam Đồng	19
17989	Xã Thiên Nhẫn	19
17689	Xã Thuần Trung	19
17335	Xã Thành Bình Thọ	19
16744	Xã Thông Thụ	19
17842	Xã Thần Lĩnh	19
17287	Xã Tiên Đồng	19
16750	Xã Tiền Phong	19
16756	Xã Tri Lễ	19
17866	Xã Trung Lộc	19
17305	Xã Tân An	19
17488	Xã Tân Châu	19
17266	Xã Tân Kỳ	19
17272	Xã Tân Phú	19
16876	Xã Tương Dương	19
17560	Xã Vân Du	19
17611	Xã Vân Tụ	19
17677	Xã Văn Hiến	19
17854	Xã Văn Kiều	19
17357	Xã Vĩnh Tường	19
17950	Xã Vạn An	19
17779	Xã Xuân Lâm	19
16909	Xã Yên Hòa	19
16912	Xã Yên Na	19
17506	Xã Yên Thành	19
18007	Xã Yên Trung	19
17380	Xã Yên Xuân	19
17662	Xã Đô Lương	19
17017	Xã Đông Hiếu	19
17878	Xã Đông Lộc	19
17530	Xã Đông Thành	19
17944	Xã Đại Huệ	19
17713	Xã Đại Đồng	19
17416	Xã Đức Châu	19
13318	Phường Châu Sơn	20
13336	Phường Duy Hà	20
13324	Phường Duy Tiên	20
13330	Phường Duy Tân	20
14329	Phường Hoa Lư	20
13366	Phường Hà Nam	20
13984	Phường Hồng Quang	20
13384	Phường Kim Bảng	20
13402	Phường Kim Thanh	20
13444	Phường Liêm Tuyền	20
13393	Phường Lê Hồ	20
13435	Phường Lý Thường Kiệt	20
13708	Phường Mỹ Lộc	20
14359	Phường Nam Hoa Lư	20
13669	Phường Nam Định	20
13396	Phường Nguyễn Úy	20
13291	Phường Phù Vân	20
13285	Phường Phủ Lý	20
13420	Phường Tam Chúc	20
14362	Phường Tam Điệp	20
13684	Phường Thiên Trường	20
13699	Phường Thành Nam	20
13363	Phường Tiên Sơn	20
14365	Phường Trung Sơn	20
13777	Phường Trường Thi	20
14533	Phường Tây Hoa Lư	20
13972	Phường Vị Khê	20
14371	Phường Yên Sơn	20
14725	Phường Yên Thắng	20
13693	Phường Đông A	20
14566	Phường Đông Hoa Lư	20
13348	Phường Đồng Văn	20
13540	Xã Bình An	20
13531	Xã Bình Giang	20
13504	Xã Bình Lục	20
14623	Xã Bình Minh	20
13501	Xã Bình Mỹ	20
13558	Xã Bình Sơn	20
13579	Xã Bắc Lý	20
14653	Xã Chất Bình	20
14056	Xã Cát Thành	20
14404	Xã Cúc Phương	20
14026	Xã Cổ Lễ	20
14482	Xã Gia Hưng	20
14389	Xã Gia Lâm	20
14524	Xã Gia Phong	20
14494	Xã Gia Trấn	20
14401	Xã Gia Tường	20
14464	Xã Gia Viễn	20
14488	Xã Gia Vân	20
14194	Xã Giao Bình	20
14182	Xã Giao Hòa	20
14179	Xã Giao Hưng	20
14161	Xã Giao Minh	20
14212	Xã Giao Ninh	20
14203	Xã Giao Phúc	20
14167	Xã Giao Thủy	20
13753	Xã Hiển Khánh	20
14281	Xã Hải An	20
14236	Xã Hải Anh	20
14248	Xã Hải Hưng	20
14215	Xã Hải Hậu	20
14287	Xã Hải Quang	20
14221	Xã Hải Thịnh	20
14218	Xã Hải Tiến	20
14308	Xã Hải Xuân	20
13927	Xã Hồng Phong	20
14614	Xã Khánh Hội	20
14611	Xã Khánh Nhạc	20
14563	Xã Khánh Thiện	20
14608	Xã Khánh Trung	20
14638	Xã Kim Sơn	20
14698	Xã Kim Đông	20
14674	Xã Lai Thành	20
13456	Xã Liêm Hà	20
13786	Xã Liên Minh	20
13573	Xã Lý Nhân	20
14071	Xã Minh Thái	20
13750	Xã Minh Tân	20
13987	Xã Nam Hồng	20
13627	Xã Nam Lý	20
14011	Xã Nam Minh	20
14005	Xã Nam Ninh	20
13966	Xã Nam Trực	20
13591	Xã Nam Xang	20
14014	Xã Nam Đồng	20
13891	Xã Nghĩa Hưng	20
13957	Xã Nghĩa Lâm	20
13918	Xã Nghĩa Sơn	20
14428	Xã Nho Quan	20
13609	Xã Nhân Hà	20
14077	Xã Ninh Cường	20
14038	Xã Ninh Giang	20
13822	Xã Phong Doanh	20
14620	Xã Phát Diệm	20
14458	Xã Phú Long	20
14407	Xã Phú Sơn	20
14062	Xã Quang Hưng	20
14647	Xã Quang Thiện	20
14452	Xã Quỳnh Lưu	20
13939	Xã Quỹ Nhất	20
13894	Xã Rạng Đông	20
13483	Xã Thanh Bình	20
13495	Xã Thanh Liêm	20
13489	Xã Thanh Lâm	20
14434	Xã Thanh Sơn	20
13594	Xã Trần Thương	20
14053	Xã Trực Ninh	20
13807	Xã Tân Minh	20
13474	Xã Tân Thanh	20
13597	Xã Vĩnh Trụ	20
13834	Xã Vũ Dương	20
13864	Xã Vạn Thắng	20
13741	Xã Vụ Bản	20
14104	Xã Xuân Giang	20
14122	Xã Xuân Hưng	20
14095	Xã Xuân Hồng	20
14089	Xã Xuân Trường	20
13870	Xã Yên Cường	20
14560	Xã Yên Khánh	20
14701	Xã Yên Mô	20
14743	Xã Yên Mạc	20
14728	Xã Yên Từ	20
13879	Xã Yên Đồng	20
13795	Xã Ý Yên	20
14500	Xã Đại Hoàng	20
14677	Xã Định Hóa	20
14746	Xã Đồng Thái	20
13900	Xã Đồng Thịnh	20
4795	Phường Hòa Bình	21
4894	Phường Kỳ Sơn	21
7894	Phường Nông Trang	21
7954	Phường Phong Châu	21
7942	Phường Phú Thọ	21
8740	Phường Phúc Yên	21
7909	Phường Thanh Miếu	21
4828	Phường Thống Nhất	21
4792	Phường Tân Hòa	21
7900	Phường Việt Trì	21
7918	Phường Vân Phú	21
8716	Phường Vĩnh Phúc	21
8707	Phường Vĩnh Yên	21
8746	Phường Xuân Hòa	21
7948	Phường Âu Cơ	21
5425	Xã An Bình	21
5395	Xã An Nghĩa	21
5245	Xã Bao La	21
8935	Xã Bình Nguyên	21
8275	Xã Bình Phú	21
8944	Xã Bình Tuyền	21
8950	Xã Bình Xuyên	21
8527	Xã Bản Nguyên	21
7996	Xã Bằng Luân	21
5047	Xã Cao Dương	21
5089	Xã Cao Phong	21
4876	Xã Cao Sơn	21
8038	Xã Chân Mộng	21
8218	Xã Chí Tiên	21
7999	Xã Chí Đám	21
8341	Xã Cẩm Khê	21
8614	Xã Cự Đồng	21
8254	Xã Dân Chủ	21
5086	Xã Dũng Tiến	21
8110	Xã Hiền Lương	21
8443	Xã Hiền Quan	21
8896	Xã Hoàng An	21
8203	Xã Hoàng Cương	21
8515	Xã Hy Cương	21
8416	Xã Hùng Việt	21
8632	Xã Hương Cần	21
8053	Xã Hạ Hòa	21
8782	Xã Hải Lựu	21
8905	Xã Hội Thịnh	21
5068	Xã Hợp Kim	21
8770	Xã Hợp Lý	21
8635	Xã Khả Cửu	21
4978	Xã Kim Bôi	21
8560	Xã Lai Đồng	21
9064	Xã Liên Châu	21
8812	Xã Liên Hòa	21
8227	Xã Liên Minh	21
4960	Xã Liên Sơn	21
8620	Xã Long Cốc	21
8494	Xã Lâm Thao	21
4924	Xã Lương Sơn	21
5362	Xã Lạc Lương	21
5266	Xã Lạc Sơn	21
5392	Xã Lạc Thủy	21
8761	Xã Lập Thạch	21
5200	Xã Mai Châu	21
5251	Xã Mai Hạ	21
8338	Xã Minh Hòa	21
8593	Xã Minh Đài	21
5158	Xã Mường Bi	21
5134	Xã Mường Hoa	21
5116	Xã Mường Thàng	21
5287	Xã Mường Vang	21
5014	Xã Mường Động	21
9052	Xã Nguyệt Đức	21
5329	Xã Ngọc Sơn	21
5290	Xã Nhân Nghĩa	21
4990	Xã Nật Sơn	21
8230	Xã Phù Ninh	21
8521	Xã Phùng Nguyên	21
8398	Xã Phú Khê	21
8236	Xã Phú Mỹ	21
5212	Xã Pà Cò	21
4873	Xã Quy Đức	21
5323	Xã Quyết Thắng	21
8173	Xã Quảng Yên	21
8848	Xã Sông Lô	21
8296	Xã Sơn Lương	21
8866	Xã Sơn Đông	21
8869	Xã Tam Dương	21
8872	Xã Tam Dương Bắc	21
9043	Xã Tam Hồng	21
8434	Xã Tam Nông	21
8824	Xã Tam Sơn	21
8911	Xã Tam Đảo	21
8152	Xã Thanh Ba	21
8542	Xã Thanh Sơn	21
8674	Xã Thanh Thủy	21
8545	Xã Thu Cúc	21
5092	Xã Thung Nai	21
8788	Xã Thái Hòa	21
5293	Xã Thượng Cốc	21
8323	Xã Thượng Long	21
4897	Xã Thịnh Minh	21
8479	Xã Thọ Văn	21
9112	Xã Thổ Tang	21
8344	Xã Tiên Lương	21
8842	Xã Tiên Lữ	21
4891	Xã Tiền Phong	21
5191	Xã Toàn Thắng	21
8311	Xã Trung Sơn	21
8245	Xã Trạm Thản	21
8686	Xã Tu Vũ	21
5128	Xã Tân Lạc	21
5206	Xã Tân Mai	21
4849	Xã Tân Pheo	21
8566	Xã Tân Sơn	21
8023	Xã Tây Cốc	21
9040	Xã Tề Lỗ	21
8377	Xã Vân Bán	21
5152	Xã Vân Sơn	21
8584	Xã Võ Miếu	21
8134	Xã Văn Lang	21
8611	Xã Văn Miếu	21
9079	Xã Vĩnh An	21
8143	Xã Vĩnh Chân	21
9100	Xã Vĩnh Hưng	21
9154	Xã Vĩnh Phú	21
9106	Xã Vĩnh Thành	21
9076	Xã Vĩnh Tường	21
8467	Xã Vạn Xuân	21
8971	Xã Xuân Lãng	21
8500	Xã Xuân Lũng	21
8305	Xã Xuân Viên	21
8590	Xã Xuân Đài	21
8113	Xã Yên Kỳ	21
8773	Xã Yên Lãng	21
9025	Xã Yên Lạc	21
8290	Xã Yên Lập	21
5305	Xã Yên Phú	21
8656	Xã Yên Sơn	21
5353	Xã Yên Thủy	21
5386	Xã Yên Trị	21
8071	Xã Đan Thượng	21
7969	Xã Đoan Hùng	21
4831	Xã Đà Bắc	21
8662	Xã Đào Xá	21
8209	Xã Đông Thành	21
8923	Xã Đại Đình	21
5347	Xã Đại Đồng	21
8914	Xã Đạo Trù	21
8431	Xã Đồng Lương	21
4846	Xã Đức Nhàn	21
21025	Phường Cẩm Thành	22
23293	Phường Kon Tum	22
21028	Phường Nghĩa Lộ	22
21478	Phường Sa Huỳnh	22
21451	Phường Trà Câu	22
21172	Phường Trương Quang Trọng	22
23302	Phường Đăk Bla	22
23284	Phường Đăk Cấm	22
21439	Phường Đức Phổ	22
21034	Xã An Phú	22
21499	Xã Ba Dinh	22
21205	Xã Ba Gia	22
21523	Xã Ba Tô	22
21484	Xã Ba Tơ	22
21490	Xã Ba Vinh	22
21529	Xã Ba Vì	22
21538	Xã Ba Xa	22
21496	Xã Ba Động	22
21100	Xã Bình Chương	22
21085	Xã Bình Minh	22
21040	Xã Bình Sơn	22
23377	Xã Bờ Y	22
21136	Xã Cà Đam	22
23383	Xã Dục Nông	22
23326	Xã Ia Chim	22
23538	Xã Ia Tơi	22
23535	Xã Ia Đal	22
21472	Xã Khánh Cường	22
23497	Xã Kon Braih	22
23476	Xã Kon Plông	22
23430	Xã Kon Đào	22
21409	Xã Long Phụng	22
21433	Xã Lân Phong	22
21361	Xã Minh Long	22
23536	Xã Mô Rai	22
23455	Xã Măng Bút	22
23446	Xã Măng Ri	22
23473	Xã Măng Đen	22
21421	Xã Mỏ Cày	22
21400	Xã Mộ Đức	22
21250	Xã Nghĩa Giang	22
21364	Xã Nghĩa Hành	22
21457	Xã Nguyễn Nghiêm	22
23365	Xã Ngọc Linh	22
23317	Xã Ngọk Bay	22
23515	Xã Ngọk Réo	22
23428	Xã Ngọk Tụ	22
21370	Xã Phước Giang	22
23530	Xã Rờ Kơi	22
23534	Xã Sa Bình	22
23392	Xã Sa Loong	22
23527	Xã Sa Thầy	22
21289	Xã Sơn Hà	22
21292	Xã Sơn Hạ	22
21325	Xã Sơn Kỳ	22
21307	Xã Sơn Linh	22
21349	Xã Sơn Mai	22
21319	Xã Sơn Thủy	22
21340	Xã Sơn Tây	22
21343	Xã Sơn Tây Hạ	22
21334	Xã Sơn Tây Thượng	22
21220	Xã Sơn Tịnh	22
21124	Xã Thanh Bồng	22
21388	Xã Thiện Tín	22
21181	Xã Thọ Phong	22
21115	Xã Trà Bồng	22
21244	Xã Trà Giang	22
21196	Xã Trường Giang	22
23425	Xã Tu Mơ Rông	22
21154	Xã Tây Trà	22
21157	Xã Tây Trà Bồng	22
21235	Xã Tư Nghĩa	22
21211	Xã Tịnh Khê	22
21061	Xã Vạn Tường	22
21238	Xã Vệ Giang	22
23356	Xã Xốp	22
23548	Xã Ya Ly	22
21385	Xã Đình Cương	22
21109	Xã Đông Sơn	22
21127	Xã Đông Trà Bồng	22
23500	Xã Đăk Hà	22
23485	Xã Đăk Kôi	22
23368	Xã Đăk Long	22
23512	Xã Đăk Mar	22
23374	Xã Đăk Môn	22
23344	Xã Đăk Plô	22
23504	Xã Đăk Pxi	22
23341	Xã Đăk Pék	22
23479	Xã Đăk Rve	22
23332	Xã Đăk Rơ Wa	22
23416	Xã Đăk Sao	22
23401	Xã Đăk Tô	22
23419	Xã Đăk Tờ Kan	22
23510	Xã Đăk Ui	22
21520	Xã Đặng Thùy Trâm	22
21548	Đặc khu Lý Sơn	22
7090	Phường An Sinh	23
6673	Phường Bãi Cháy	23
7081	Phường Bình Khê	23
6658	Phường Cao Xanh	23
6793	Phường Cẩm Phả	23
6781	Phường Cửa Ông	23
7147	Phường Hiệp Hòa	23
7114	Phường Hoàng Quế	23
7030	Phường Hoành Bồ	23
7168	Phường Hà An	23
6676	Phường Hà Lầm	23
6652	Phường Hà Tu	23
6688	Phường Hạ Long	23
6685	Phường Hồng Gai	23
7180	Phường Liên Hòa	23
6712	Phường Móng Cái 1	23
6709	Phường Móng Cái 2	23
6736	Phường Móng Cái 3	23
6760	Phường Mông Dương	23
7069	Phường Mạo Khê	23
7183	Phường Phong Cốc	23
6778	Phường Quang Hanh	23
7132	Phường Quảng Yên	23
6706	Phường Tuần Châu	23
6811	Phường Uông Bí	23
6661	Phường Việt Hưng	23
6820	Phường Vàng Danh	23
6832	Phường Yên Tử	23
7135	Phường Đông Mai	23
7093	Phường Đông Triều	23
6970	Xã Ba Chẽ	23
6838	Xã Bình Liêu	23
6967	Xã Cái Chiên	23
6841	Xã Hoành Mô	23
6799	Xã Hải Hòa	23
6886	Xã Hải Lạng	23
6733	Xã Hải Ninh	23
6724	Xã Hải Sơn	23
6979	Xã Kỳ Thượng	23
6985	Xã Lương Minh	23
6856	Xã Lục Hồn	23
6922	Xã Quảng Hà	23
7054	Xã Quảng La	23
6913	Xã Quảng Tân	23
6931	Xã Quảng Đức	23
7060	Xã Thống Nhất	23
6862	Xã Tiên Yên	23
6757	Xã Vĩnh Thực	23
6874	Xã Điền Xá	23
6877	Xã Đông Ngũ	23
6946	Xã Đường Hoa	23
6895	Xã Đầm Hà	23
7192	Đặc khu Cô Tô	23
6994	Đặc khu Vân Đồn	23
19009	Phường Ba Đồn	24
19066	Phường Bắc Gianh	24
19351	Phường Nam Đông Hà	24
19360	Phường Quảng Trị	24
19333	Phường Đông Hà	24
18880	Phường Đồng Hới	24
18871	Phường Đồng Sơn	24
18859	Phường Đồng Thuận	24
19483	Xã A Dơi	24
19567	Xã Ba Lòng	24
19126	Xã Bắc Trạch	24
19501	Xã Bến Hải	24
19366	Xã Bến Quan	24
19141	Xã Bố Trạch	24
19255	Xã Cam Hồng	24
19597	Xã Cam Lộ	24
19537	Xã Cồn Tiên	24
19414	Xã Cửa Tùng	24
19496	Xã Cửa Việt	24
19681	Xã Diên Sanh	24
18904	Xã Dân Hóa	24
19495	Xã Gio Linh	24
19603	Xã Hiếu Giang	24
19111	Xã Hoàn Lão	24
19033	Xã Hòa Trạch	24
19555	Xã Hướng Hiệp	24
19435	Xã Hướng Lập	24
19441	Xã Hướng Phùng	24
19702	Xã Hải Lăng	24
19429	Xã Khe Sanh	24
19318	Xã Kim Ngân	24
18943	Xã Kim Phú	24
18922	Xã Kim Điền	24
19594	Xã La Lay	24
19432	Xã Lao Bảo	24
19489	Xã Lìa	24
19246	Xã Lệ Ninh	24
19249	Xã Lệ Thủy	24
18901	Xã Minh Hóa	24
19741	Xã Mỹ Thủy	24
19075	Xã Nam Ba Đồn	24
19639	Xã Nam Cửa Việt	24
19093	Xã Nam Gianh	24
19735	Xã Nam Hải Lăng	24
19198	Xã Nam Trạch	24
19225	Xã Ninh Châu	24
19138	Xã Phong Nha	24
19021	Xã Phú Trạch	24
19207	Xã Quảng Ninh	24
19057	Xã Quảng Trạch	24
19288	Xã Sen Ngư	24
19147	Xã Thượng Trạch	24
19645	Xã Triệu Bình	24
19654	Xã Triệu Cơ	24
19624	Xã Triệu Phong	24
19030	Xã Trung Thuần	24
19237	Xã Trường Ninh	24
19309	Xã Trường Phú	24
19204	Xã Trường Sơn	24
18991	Xã Tuyên Bình	24
18997	Xã Tuyên Hóa	24
18958	Xã Tuyên Lâm	24
18985	Xã Tuyên Phú	24
18952	Xã Tuyên Sơn	24
19588	Xã Tà Rụt	24
19051	Xã Tân Gianh	24
19462	Xã Tân Lập	24
19291	Xã Tân Mỹ	24
18919	Xã Tân Thành	24
19372	Xã Vĩnh Hoàng	24
19363	Xã Vĩnh Linh	24
19405	Xã Vĩnh Thủy	24
19699	Xã Vĩnh Định	24
19669	Xã Ái Tử	24
19564	Xã Đakrông	24
19159	Xã Đông Trạch	24
18949	Xã Đồng Lê	24
19742	Đặc khu Cồn Cỏ	24
3664	Phường Chiềng An	25
3670	Phường Chiềng Cơi	25
3679	Phường Chiềng Sinh	25
3980	Phường Mộc Châu	25
3979	Phường Mộc Sơn	25
3982	Phường Thảo Nguyên	25
3646	Phường Tô Hiệu	25
4033	Phường Vân Sơn	25
3724	Xã Bình Thuận	25
4171	Xã Bó Sinh	25
3856	Xã Bắc Yên	25
3850	Xã Chiềng Hoa	25
4078	Xã Chiềng Hặc	25
4204	Xã Chiềng Khoong	25
4222	Xã Chiềng Khương	25
3754	Xã Chiềng La	25
3814	Xã Chiềng Lao	25
4132	Xã Chiềng Mai	25
4123	Xã Chiềng Mung	25
4108	Xã Chiềng Sung	25
4195	Xã Chiềng Sơ	25
3985	Xã Chiềng Sơn	25
3892	Xã Chiềng Sại	25
3781	Xã Co Mạ	25
3922	Xã Gia Phù	25
4210	Xã Huổi Một	25
3961	Xã Kim Bon	25
3763	Xã Long Hẹ	25
4096	Xã Lóng Phiêng	25
4045	Xã Lóng Sập	25
4105	Xã Mai Sơn	25
3799	Xã Muổi Nọi	25
3943	Xã Mường Bang	25
3760	Xã Mường Bám	25
3847	Xã Mường Bú	25
4117	Xã Mường Chanh	25
3688	Xã Mường Chiên	25
3907	Xã Mường Cơi	25
3694	Xã Mường Giôn	25
4219	Xã Mường Hung	25
3757	Xã Mường Khiêng	25
3808	Xã Mường La	25
4240	Xã Mường Lèo	25
4246	Xã Mường Lạn	25
4183	Xã Mường Lầm	25
3712	Xã Mường Sại	25
3727	Xã Mường É	25
3820	Xã Ngọc Chiến	25
3784	Xã Nậm Lầu	25
4186	Xã Nậm Ty	25
4144	Xã Phiêng Cằm	25
4099	Xã Phiêng Khoài	25
4159	Xã Phiêng Pằn	25
3910	Xã Phù Yên	25
4228	Xã Púng Bánh	25
3871	Xã Pắc Ngà	25
3703	Xã Quỳnh Nhai	25
4006	Xã Song Khủa	25
3901	Xã Suối Tọ	25
4168	Xã Sông Mã	25
4231	Xã Sốp Cộp	25
3721	Xã Thuận Châu	25
4136	Xã Tà Hộc	25
3868	Xã Tà Xùa	25
3970	Xã Tân Phong	25
3997	Xã Tân Yên	25
4018	Xã Tô Múa	25
3958	Xã Tường Hạ	25
3880	Xã Tạ Khoa	25
4048	Xã Vân Hồ	25
4057	Xã Xuân Nha	25
3862	Xã Xím Vàng	25
4075	Xã Yên Châu	25
4087	Xã Yên Sơn	25
4000	Xã Đoàn Kết	25
14812	Phường Bỉm Sơn	26
14758	Phường Hàm Rồng	26
14797	Phường Hạc Thành	26
16645	Phường Hải Bình	26
16597	Phường Hải Lĩnh	26
16516	Phường Nam Sầm Sơn	26
16654	Phường Nghi Sơn	26
15925	Phường Nguyệt Viên	26
16576	Phường Ngọc Sơn	26
14818	Phường Quang Trung	26
16522	Phường Quảng Phú	26
16531	Phường Sầm Sơn	26
16624	Phường Trúc Lâm	26
16594	Phường Tân Dân	26
16561	Phường Tĩnh Gia	26
16609	Phường Đào Duy Từ	26
16417	Phường Đông Quang	26
16378	Phường Đông Sơn	26
15853	Phường Đông Tiến	26
15766	Xã An Nông	26
16171	Xã Ba Đình	26
15382	Xã Biện Thượng	26
14923	Xã Bá Thước	26
15607	Xã Bát Mọt	26
16591	Xã Các Sơn	26
16369	Xã Công Chính	26
15142	Xã Cẩm Thạch	26
15127	Xã Cẩm Thủy	26
15178	Xã Cẩm Tân	26
15148	Xã Cẩm Tú	26
15163	Xã Cẩm Vân	26
14959	Xã Cổ Lũng	26
15043	Xã Giao An	26
14896	Xã Hiền Kiệt	26
16072	Xã Hoa Lộc	26
15286	Xã Hoạt Giang	26
15976	Xã Hoằng Châu	26
15880	Xã Hoằng Giang	26
15865	Xã Hoằng Hóa	26
15961	Xã Hoằng Lộc	26
15889	Xã Hoằng Phú	26
15910	Xã Hoằng Sơn	26
16000	Xã Hoằng Thanh	26
15991	Xã Hoằng Tiến	26
15274	Xã Hà Long	26
15271	Xã Hà Trung	26
16186	Xã Hóa Quỳ	26
16012	Xã Hậu Lộc	26
16138	Xã Hồ Vương	26
14869	Xã Hồi Xuân	26
15682	Xã Hợp Tiến	26
15187	Xã Kim Tân	26
15112	Xã Kiên Thọ	26
15544	Xã Lam Sơn	26
15055	Xã Linh Sơn	26
15634	Xã Luận Thành	26
15298	Xã Lĩnh Toại	26
16438	Xã Lưu Vệ	26
15628	Xã Lương Sơn	26
15124	Xã Minh Sơn	26
14866	Xã Mường Chanh	26
14845	Xã Mường Lát	26
14854	Xã Mường Lý	26
15025	Xã Mường Mìn	26
16249	Xã Mậu Lâm	26
15013	Xã Na Mèo	26
14902	Xã Nam Xuân	26
16144	Xã Nga An	26
16093	Xã Nga Sơn	26
16114	Xã Nga Thắng	26
15106	Xã Nguyệt Ấn	26
15091	Xã Ngọc Liên	26
15061	Xã Ngọc Lặc	26
15250	Xã Ngọc Trạo	26
14864	Xã Nhi Sơn	26
16228	Xã Như Thanh	26
16174	Xã Như Xuân	26
16279	Xã Nông Cống	26
14878	Xã Phú Lệ	26
14890	Xã Phú Xuân	26
14956	Xã Pù Luông	26
14863	Xã Pù Nhi	26
15016	Xã Quan Sơn	26
14860	Xã Quang Chiểu	26
14953	Xã Quý Lương	26
15412	Xã Quý Lộc	26
16543	Xã Quảng Bình	26
16489	Xã Quảng Chính	26
16498	Xã Quảng Ngọc	26
16540	Xã Quảng Ninh	26
16480	Xã Quảng Yên	26
15553	Xã Sao Vàng	26
15010	Xã Sơn Thủy	26
15022	Xã Sơn Điện	26
14848	Xã Tam Chung	26
15019	Xã Tam Lư	26
15007	Xã Tam Thanh	26
16273	Xã Thanh Kỳ	26
16213	Xã Thanh Phong	26
16222	Xã Thanh Quân	26
14908	Xã Thiên Phủ	26
14980	Xã Thiết Ống	26
15772	Xã Thiệu Hóa	26
15796	Xã Thiệu Quang	26
15778	Xã Thiệu Tiến	26
15820	Xã Thiệu Toán	26
15835	Xã Thiệu Trung	26
15229	Xã Thành Vinh	26
16342	Xã Thăng Bình	26
15646	Xã Thường Xuân	26
16225	Xã Thượng Ninh	26
15211	Xã Thạch Bình	26
15085	Xã Thạch Lập	26
15199	Xã Thạch Quảng	26
15643	Xã Thắng Lộc	26
16309	Xã Thắng Lợi	26
15667	Xã Thọ Bình	26
15505	Xã Thọ Long	26
15568	Xã Thọ Lập	26
15754	Xã Thọ Ngọc	26
15763	Xã Thọ Phú	26
15499	Xã Thọ Xuân	26
16549	Xã Tiên Trang	26
16021	Xã Triệu Lộc	26
15664	Xã Triệu Sơn	26
16297	Xã Trung Chính	26
15001	Xã Trung Hạ	26
14857	Xã Trung Lý	26
14875	Xã Trung Sơn	26
14872	Xã Trung Thành	26
16636	Xã Trường Lâm	26
16348	Xã Trường Văn	26
15715	Xã Tân Ninh	26
15661	Xã Tân Thành	26
16108	Xã Tân Tiến	26
15361	Xã Tây Đô	26
16363	Xã Tượng Lĩnh	26
15316	Xã Tống Sơn	26
15190	Xã Vân Du	26
14974	Xã Văn Nho	26
15049	Xã Văn Phú	26
15349	Xã Vĩnh Lộc	26
16078	Xã Vạn Lộc	26
15622	Xã Vạn Xuân	26
16177	Xã Xuân Bình	26
15658	Xã Xuân Chinh	26
16234	Xã Xuân Du	26
15520	Xã Xuân Hòa	26
15592	Xã Xuân Lập	26
16258	Xã Xuân Thái	26
15574	Xã Xuân Tín	26
15031	Xã Yên Khương	26
15610	Xã Yên Nhân	26
15442	Xã Yên Ninh	26
15409	Xã Yên Phú	26
15034	Xã Yên Thắng	26
16264	Xã Yên Thọ	26
15421	Xã Yên Trường	26
15469	Xã Yên Định	26
14950	Xã Điền Lư	26
14932	Xã Điền Quang	26
16033	Xã Đông Thành	26
15448	Xã Định Hòa	26
15457	Xã Định Tân	26
15058	Xã Đồng Lương	26
15724	Xã Đồng Tiến	26
5533	Phường Bá Xuyên	27
5528	Phường Bách Quang	27
1843	Phường Bắc Kạn	27
5467	Phường Gia Sàng	27
5710	Phường Linh Sơn	27
5443	Phường Phan Đình Phùng	27
5857	Phường Phúc Thuận	27
5860	Phường Phổ Yên	27
5482	Phường Quan Triều	27
5455	Phường Quyết Thắng	27
5518	Phường Sông Công	27
5899	Phường Trung Thành	27
5500	Phường Tích Lương	27
5890	Phường Vạn Xuân	27
1840	Phường Đức Xuân	27
5809	Xã An Khánh	27
1906	Xã Ba Bể	27
5605	Xã Bình Thành	27
5587	Xã Bình Yên	27
2014	Xã Bạch Thông	27
1864	Xã Bằng Thành	27
1942	Xã Bằng Vân	27
1879	Xã Cao Minh	27
2086	Xã Chợ Mới	27
1912	Xã Chợ Rã	27
2020	Xã Chợ Đồn	27
2185	Xã Côn Minh	27
2152	Xã Cường Lợi	27
2008	Xã Cẩm Giàng	27
5755	Xã Dân Tiến	27
1960	Xã Hiệp Lực	27
5632	Xã Hợp Thành	27
5953	Xã Kha Sơn	27
5551	Xã Kim Phượng	27
5818	Xã La Bằng	27
5740	Xã La Hiên	27
5542	Xã Lam Vỹ	27
2155	Xã Na Rì	27
2026	Xã Nam Cường	27
5707	Xã Nam Hòa	27
5722	Xã Nghinh Tường	27
1882	Xã Nghiên Loan	27
2071	Xã Nghĩa Tá	27
1954	Xã Ngân Sơn	27
1936	Xã Nà Phặc	27
1849	Xã Phong Quang	27
5908	Xã Phú Bình	27
5611	Xã Phú Lương	27
5788	Xã Phú Lạc	27
5800	Xã Phú Thịnh	27
5773	Xã Phú Xuyên	27
5602	Xã Phú Đình	27
1894	Xã Phúc Lộc	27
5563	Xã Phượng Tiến	27
1969	Xã Phủ Thông	27
5674	Xã Quang Sơn	27
5851	Xã Quân Chu	27
2038	Xã Quảng Bạch	27
5719	Xã Sảng Mộc	27
2101	Xã Thanh Mai	27
2107	Xã Thanh Thịnh	27
5881	Xã Thành Công	27
1921	Xã Thượng Minh	27
1957	Xã Thượng Quan	27
5725	Xã Thần Sa	27
5581	Xã Trung Hội	27
5746	Xã Tràng Xá	27
5662	Xã Trại Cau	27
2176	Xã Trần Phú	27
5503	Xã Tân Cương	27
5917	Xã Tân Khánh	27
2104	Xã Tân Kỳ	27
5923	Xã Tân Thành	27
5641	Xã Vô Tranh	27
5716	Xã Võ Nhai	27
5680	Xã Văn Hán	27
2143	Xã Văn Lang	27
5665	Xã Văn Lăng	27
1981	Xã Vĩnh Thông	27
5845	Xã Vạn Phú	27
2191	Xã Xuân Dương	27
2116	Xã Yên Bình	27
2083	Xã Yên Phong	27
2044	Xã Yên Thịnh	27
5620	Xã Yên Trạch	27
5941	Xã Điềm Thụy	27
5488	Xã Đại Phúc	27
5830	Xã Đại Từ	27
5569	Xã Định Hóa	27
5692	Xã Đồng Hỷ	27
1933	Xã Đồng Phúc	27
5776	Xã Đức Lương	27
2512	Phường An Tường	28
2524	Phường Bình Thuận	28
694	Phường Hà Giang 1	28
691	Phường Hà Giang 2	28
2215	Phường Minh Xuân	28
2509	Phường Mỹ Lâm	28
2212	Phường Nông Tiến	28
2296	Xã Bình An	28
2548	Xã Bình Ca	28
2404	Xã Bình Xa	28
976	Xã Bạch Ngọc	28
2380	Xã Bạch Xa	28
832	Xã Bạch Đích	28
1024	Xã Bản Máy	28
991	Xã Bắc Mê	28
1153	Xã Bắc Quang	28
1180	Xã Bằng Hành	28
1246	Xã Bằng Lang	28
952	Xã Cao Bồ	28
2287	Xã Chiêm Hóa	28
883	Xã Cán Tỷ	28
2245	Xã Côn Lôn	28
871	Xã Du Già	28
985	Xã Giáp Trung	28
1021	Xã Hoàng Su Phì	28
2374	Xã Hàm Yên	28
2353	Xã Hòa An	28
1201	Xã Hùng An	28
2455	Xã Hùng Lợi	28
2425	Xã Hùng Đức	28
1084	Xã Hồ Thầu	28
2608	Xã Hồng Sơn	28
2260	Xã Hồng Thái	28
1147	Xã Khuôn Lùng	28
802	Xã Khâu Vai	28
2350	Xã Kim Bình	28
2332	Xã Kiên Đài	28
2437	Xã Kiến Thiết	28
937	Xã Lao Chải	28
970	Xã Linh Hồ	28
1192	Xã Liên Hiệp	28
2266	Xã Lâm Bình	28
901	Xã Lùng Tám	28
715	Xã Lũng Cú	28
763	Xã Lũng Phìn	28
2434	Xã Lực Hành	28
994	Xã Minh Ngọc	28
2302	Xã Minh Quang	28
982	Xã Minh Sơn	28
2554	Xã Minh Thanh	28
919	Xã Minh Tân	28
769	Xã Mèo Vạc	28
847	Xã Mậu Duệ	28
889	Xã Nghĩa Thuận	28
859	Xã Ngọc Long	28
700	Xã Ngọc Đường	28
2530	Xã Nhữ Khê	28
817	Xã Niêm Sơn	28
2221	Xã Nà Hang	28
1141	Xã Nấm Dẩn	28
1075	Xã Nậm Dịch	28
2392	Xã Phù Lưu	28
706	Xã Phú Linh	28
2611	Xã Phú Lương	28
745	Xã Phố Bảng	28
1096	Xã Pà Vầy Sủ	28
1057	Xã Pờ Ly Ngài	28
1237	Xã Quang Bình	28
874	Xã Quản Bạ	28
1144	Xã Quảng Nguyên	28
733	Xã Sà Phìn	28
2536	Xã Sơn Dương	28
2620	Xã Sơn Thủy	28
778	Xã Sơn Vĩ	28
787	Xã Sủng Máng	28
928	Xã Thanh Thủy	28
922	Xã Thuận Hòa	28
1033	Xã Thàng Tín	28
2494	Xã Thái Bình	28
2419	Xã Thái Hòa	28
2407	Xã Thái Sơn	28
1090	Xã Thông Nguyên	28
2269	Xã Thượng Lâm	28
2239	Xã Thượng Nông	28
958	Xã Thượng Sơn	28
829	Xã Thắng Mố	28
1225	Xã Tiên Nguyên	28
1261	Xã Tiên Yên	28
2359	Xã Tri Phú	28
2305	Xã Trung Hà	28
2458	Xã Trung Sơn	28
1117	Xã Trung Thịnh	28
2623	Xã Trường Sinh	28
808	Xã Tát Ngà	28
2320	Xã Tân An	28
2470	Xã Tân Long	28
2308	Xã Tân Mỹ	28
1171	Xã Tân Quang	28
2578	Xã Tân Thanh	28
1051	Xã Tân Tiến	28
2545	Xã Tân Trào	28
1243	Xã Tân Trịnh	28
925	Xã Tùng Bá	28
892	Xã Tùng Vài	28
967	Xã Việt Lâm	28
1156	Xã Vĩnh Tuy	28
913	Xã Vị Xuyên	28
1255	Xã Xuân Giang	28
2449	Xã Xuân Vân	28
1108	Xã Xín Mần	28
1006	Xã Yên Cường	28
2248	Xã Yên Hoa	28
2317	Xã Yên Lập	28
820	Xã Yên Minh	28
2365	Xã Yên Nguyên	28
2398	Xã Yên Phú	28
2473	Xã Yên Sơn	28
1234	Xã Yên Thành	28
2572	Xã Đông Thọ	28
1012	Xã Đường Hồng	28
865	Xã Đường Thượng	28
1165	Xã Đồng Tâm	28
721	Xã Đồng Văn	28
1216	Xã Đồng Yên	28
25732	Phường An Tịnh	29
25480	Phường Bình Minh	29
25672	Phường Gia Lộc	29
25654	Phường Gò Dầu	29
25645	Phường Hòa Thành	29
27715	Phường Khánh Hậu	29
27787	Phường Kiến Tường	29
27694	Phường Long An	29
25630	Phường Long Hoa	29
25567	Phường Ninh Thạnh	29
25633	Phường Thanh Điền	29
25708	Phường Trảng Bàng	29
27712	Phường Tân An	29
25459	Phường Tân Ninh	29
28243	Xã An Lục Long	29
27943	Xã An Ninh	29
27793	Xã Bình Hiệp	29
27811	Xã Bình Hòa	29
27868	Xã Bình Thành	29
28015	Xã Bình Đức	29
25681	Xã Bến Cầu	29
27991	Xã Bến Lức	29
25585	Xã Châu Thành	29
28159	Xã Cần Giuộc	29
28108	Xã Cần Đước	29
25573	Xã Cầu Khởi	29
25552	Xã Dương Minh Châu	29
27952	Xã Hiệp Hòa	29
25606	Xã Hòa Hội	29
27979	Xã Hòa Khánh	29
25711	Xã Hưng Thuận	29
27727	Xã Hưng Điền	29
25588	Xã Hảo Đước	29
27931	Xã Hậu Nghĩa	29
27841	Xã Hậu Thạnh	29
27763	Xã Khánh Hưng	29
28126	Xã Long Cang	29
25684	Xã Long Chữ	29
28144	Xã Long Hựu	29
25702	Xã Long Thuận	29
28003	Xã Lương Hòa	29
25579	Xã Lộc Ninh	29
27823	Xã Mộc Hóa	29
28066	Xã Mỹ An	29
27976	Xã Mỹ Hạnh	29
28132	Xã Mỹ Lệ	29
28177	Xã Mỹ Lộc	29
27907	Xã Mỹ Quý	29
28051	Xã Mỹ Thạnh	29
28018	Xã Mỹ Yên	29
27838	Xã Nhơn Hòa Lập	29
27856	Xã Nhơn Ninh	29
28087	Xã Nhựt Tảo	29
25621	Xã Ninh Điền	29
25729	Xã Phước Chỉ	29
28165	Xã Phước Lý	29
25663	Xã Phước Thạnh	29
25591	Xã Phước Vinh	29
28201	Xã Phước Vĩnh Tây	29
28114	Xã Rạch Kiến	29
28225	Xã Thuận Mỹ	29
25498	Xã Thạnh Bình	29
27865	Xã Thạnh Hóa	29
27994	Xã Thạnh Lợi	29
27877	Xã Thạnh Phước	29
25657	Xã Thạnh Đức	29
28036	Xã Thủ Thừa	29
25666	Xã Truông Mít	29
25510	Xã Trà Vong	29
27775	Xã Tuyên Bình	29
27817	Xã Tuyên Thạnh	29
25486	Xã Tân Biên	29
25516	Xã Tân Châu	29
25531	Xã Tân Hòa	29
27721	Xã Tân Hưng	29
25525	Xã Tân Hội	29
28072	Xã Tân Long	29
28138	Xã Tân Lân	29
25489	Xã Tân Lập	29
25549	Xã Tân Phú	29
25534	Xã Tân Thành	29
27826	Xã Tân Thạnh	29
28075	Xã Tân Trụ	29
27889	Xã Tân Tây	29
28207	Xã Tân Tập	29
25522	Xã Tân Đông	29
28210	Xã Tầm Vu	29
28093	Xã Vàm Cỏ	29
27748	Xã Vĩnh Châu	29
28222	Xã Vĩnh Công	29
27757	Xã Vĩnh Hưng	29
27736	Xã Vĩnh Thạnh	29
27898	Xã Đông Thành	29
27925	Xã Đức Huệ	29
27937	Xã Đức Hòa	29
27964	Xã Đức Lập	29
28777	Phường An Hội	30
29771	Phường Bình Minh	30
28789	Phường Bến Tre	30
29770	Phường Cái Vồn	30
29512	Phường Duyên Hải	30
29398	Phường Hòa Thuận	30
29551	Phường Long Châu	30
29263	Phường Long Đức	30
29254	Phường Nguyệt Hóa	30
28756	Phường Phú Khương	30
28858	Phường Phú Tân	30
29557	Phường Phước Hậu	30
28783	Phường Sơn Đông	30
29590	Phường Thanh Đức	30
29242	Phường Trà Vinh	30
29516	Phường Trường Long Hòa	30
29593	Phường Tân Hạnh	30
29566	Phường Tân Ngãi	30
29812	Phường Đông Thành	30
29584	Xã An Bình	30
29158	Xã An Hiệp	30
29143	Xã An Ngãi Trung	30
29317	Xã An Phú Tân	30
29224	Xã An Qui	30
29275	Xã An Trường	30
28957	Xã An Định	30
29110	Xã Ba Tri	30
29287	Xã Bình Phú	30
29638	Xã Bình Phước	30
29050	Xã Bình Đại	30
29125	Xã Bảo Thạnh	30
28996	Xã Châu Hòa	30
29083	Xã Châu Hưng	30
29374	Xã Châu Thành	30
28870	Xã Chợ Lách	30
29266	Xã Càng Long	30
29728	Xã Cái Ngang	30
29641	Xã Cái Nhum	30
29308	Xã Cầu Kè	30
29416	Xã Cầu Ngang	30
28807	Xã Giao Long	30
28984	Xã Giồng Trôm	30
29701	Xã Hiếu Phụng	30
29713	Xã Hiếu Thành	30
29455	Xã Hiệp Mỹ	30
29489	Xã Hàm Giang	30
29830	Xã Hòa Bình	30
29734	Xã Hòa Hiệp	30
29410	Xã Hòa Minh	30
29362	Xã Hùng Hòa	30
28901	Xã Hưng Khánh Trung	30
29407	Xã Hưng Mỹ	30
29044	Xã Hưng Nhượng	30
28981	Xã Hương Mỹ	30
29506	Xã Long Hiệp	30
29413	Xã Long Hòa	30
29602	Xã Long Hồ	30
29518	Xã Long Hữu	30
29513	Xã Long Thành	30
29533	Xã Long Vĩnh	30
29476	Xã Lưu Nghiệp Anh	30
28987	Xã Lương Hòa	30
28993	Xã Lương Phú	30
29077	Xã Lộc Thuận	30
29857	Xã Lục Sĩ Thành	30
28903	Xã Mỏ Cày	30
29122	Xã Mỹ Chánh Hòa	30
29419	Xã Mỹ Long	30
29788	Xã Mỹ Thuận	30
29767	Xã Ngãi Tứ	30
29530	Xã Ngũ Lạc	30
28948	Xã Nhuận Phú Tân	30
29623	Xã Nhơn Phú	30
29302	Xã Nhị Long	30
29446	Xã Nhị Trường	30
29329	Xã Phong Thạnh	30
28879	Xã Phú Phụng	30
29611	Xã Phú Quới	30
29062	Xã Phú Thuận	30
28810	Xã Phú Túc	30
29020	Xã Phước Long	30
28915	Xã Phước Mỹ Trung	30
29668	Xã Quới An	30
29677	Xã Quới Thiện	30
29191	Xã Quới Điền	30
29386	Xã Song Lộc	30
29740	Xã Song Phú	30
29719	Xã Tam Bình	30
29335	Xã Tam Ngãi	30
28969	Xã Thành Thới	30
29221	Xã Thạnh Hải	30
29227	Xã Thạnh Phong	30
29182	Xã Thạnh Phú	30
29104	Xã Thạnh Phước	30
29089	Xã Thạnh Trị	30
29107	Xã Thới Thuận	30
28861	Xã Tiên Thủy	30
29341	Xã Tiểu Cần	30
29683	Xã Trung Hiệp	30
29698	Xã Trung Ngãi	30
29659	Xã Trung Thành	30
29836	Xã Trà Côn	30
29461	Xã Trà Cú	30
29821	Xã Trà Ôn	30
29278	Xã Tân An	30
29029	Xã Tân Hào	30
29371	Xã Tân Hòa	30
29653	Xã Tân Long Hội	30
29785	Xã Tân Lược	30
28840	Xã Tân Phú	30
29800	Xã Tân Quới	30
28921	Xã Tân Thành Bình	30
29167	Xã Tân Thủy	30
29137	Xã Tân Xuân	30
29365	Xã Tập Ngãi	30
29467	Xã Tập Sơn	30
29431	Xã Vinh Kim	30
28894	Xã Vĩnh Thành	30
29845	Xã Vĩnh Xuân	30
29497	Xã Đôn Châu	30
29536	Xã Đông Hải	30
29491	Xã Đại An	30
29194	Xã Đại Điền	30
28945	Xã Đồng Khởi	30
3151	Phường Mường Lay	31
3334	Phường Mường Thanh	31
3127	Phường Điện Biên Phủ	31
3301	Xã Búng Lao	31
3283	Xã Chiềng Sinh	31
3175	Xã Chà Tở	31
3166	Xã Mường Chà	31
3214	Xã Mường Luân	31
3313	Xã Mường Lạn	31
3268	Xã Mường Mùn	31
3368	Xã Mường Nhà	31
3160	Xã Mường Nhé	31
3325	Xã Mường Phăng	31
3202	Xã Mường Pồn	31
3163	Xã Mường Toong	31
3181	Xã Mường Tùng	31
3256	Xã Mường Ảng	31
3172	Xã Na Sang	31
3203	Xã Na Son	31
3176	Xã Nà Bủng	31
3169	Xã Nà Hỳ	31
3316	Xã Nà Tấu	31
3358	Xã Núa Ngam	31
3162	Xã Nậm Kè	31
3194	Xã Nậm Nèn	31
3193	Xã Pa Ham	31
3382	Xã Phình Giàng	31
3370	Xã Pu Nhi	31
3260	Xã Pú Nhung	31
3295	Xã Quài Tở	31
3164	Xã Quảng Lâm	31
3356	Xã Sam Mứn	31
3199	Xã Si Pa Phìn	31
3244	Xã Sáng Nhè	31
3226	Xã Sín Chải	31
3158	Xã Sín Thầu	31
3241	Xã Sính Phình	31
3352	Xã Thanh An	31
3328	Xã Thanh Nưa	31
3349	Xã Thanh Yên	31
3253	Xã Tuần Giáo	31
3385	Xã Tìa Dình	31
3217	Xã Tủa Chùa	31
3220	Xã Tủa Thàng	31
3208	Xã Xa Dung	31
24305	Phường Buôn Hồ	32
24133	Phường Buôn Ma Thuột	32
22045	Phường Bình Kiến	32
24340	Phường Cư Bao	32
24169	Phường Ea Kao	32
22261	Phường Hòa Hiệp	32
22240	Phường Phú Yên	32
22051	Phường Sông Cầu	32
24154	Phường Thành Nhất	32
22015	Phường Tuy Hòa	32
24163	Phường Tân An	32
24121	Phường Tân Lập	32
22076	Phường Xuân Đài	32
22258	Phường Đông Hòa	32
24235	Xã Buôn Đôn	32
24301	Xã Cuôr Đăng	32
24280	Xã Cư M'gar	32
24436	Xã Cư M'ta	32
24415	Xã Cư Prao	32
24478	Xã Cư Pui	32
24313	Xã Cư Pơng	32
24406	Xã Cư Yang	32
24454	Xã Dang Kang	32
24346	Xã Dliê Ya	32
24561	Xã Dray Bhăng	32
24568	Xã Dur Kmăl	32
24229	Xã Ea Bung	32
22225	Xã Ea Bá	32
24328	Xã Ea Drông	32
24181	Xã Ea Drăng	32
24184	Xã Ea H'Leo	32
24187	Xã Ea Hiao	32
24373	Xã Ea Kar	32
24208	Xã Ea Khăl	32
24265	Xã Ea Kiết	32
24496	Xã Ea Kly	32
24505	Xã Ea Knuếc	32
24376	Xã Ea Knốp	32
24544	Xã Ea Ktur	32
22237	Xã Ea Ly	32
24286	Xã Ea M'Droh	32
24559	Xã Ea Na	32
24540	Xã Ea Ning	32
24250	Xã Ea Nuôl	32
24502	Xã Ea Phê	32
24400	Xã Ea Păl	32
24433	Xã Ea Riêng	32
24217	Xã Ea Rốk	32
24211	Xã Ea Súp	32
24445	Xã Ea Trang	32
24277	Xã Ea Tul	32
24241	Xã Ea Wer	32
24193	Xã Ea Wy	32
24403	Xã Ea Ô	32
22285	Xã Hòa Mỹ	32
24175	Xã Hòa Phú	32
24472	Xã Hòa Sơn	32
22276	Xã Hòa Thịnh	32
22291	Xã Hòa Xuân	32
24214	Xã Ia Lốp	32
24221	Xã Ia Rvê	32
24538	Xã Krông Ana	32
24448	Xã Krông Bông	32
24310	Xã Krông Búk	32
24604	Xã Krông Nô	32
24343	Xã Krông Năng	32
24490	Xã Krông Pắc	32
24444	Xã Krông Á	32
24580	Xã Liên Sơn Lắk	32
24412	Xã M'Drắk	32
24607	Xã Nam Ka	32
22319	Xã Phú Hòa 1	32
22303	Xã Phú Hòa 2	32
22096	Xã Phú Mỡ	32
24364	Xã Phú Xuân	32
24316	Xã Pơng Drang	32
24259	Xã Quảng Phú	32
22192	Xã Suối Trai	32
22207	Xã Sông Hinh	32
22165	Xã Sơn Hòa	32
22250	Xã Sơn Thành	32
24352	Xã Tam Giang	32
22114	Xã Tuy An Bắc	32
22153	Xã Tuy An Nam	32
22132	Xã Tuy An Tây	32
22120	Xã Tuy An Đông	32
24526	Xã Tân Tiến	32
22255	Xã Tây Hòa	32
22171	Xã Tây Sơn	32
22177	Xã Vân Hòa	32
24529	Xã Vụ Bổn	32
22060	Xã Xuân Cảnh	32
22090	Xã Xuân Lãnh	32
22057	Xã Xuân Lộc	32
22111	Xã Xuân Phước	32
22075	Xã Xuân Thọ	32
24484	Xã Yang Mao	32
22147	Xã Ô Loan	32
24595	Xã Đắk Liêng	32
24598	Xã Đắk Phơi	32
22081	Xã Đồng Xuân	32
22222	Xã Đức Bình	32
25333	Phường An Lộc	33
26068	Phường Biên Hòa	33
25326	Phường Bình Long	33
26089	Phường Bình Lộc	33
25195	Phường Bình Phước	33
26098	Phường Bảo Vinh	33
25432	Phường Chơn Thành	33
26113	Phường Hàng Gòn	33
26005	Phường Hố Nai	33
26020	Phường Long Bình	33
26380	Phường Long Hưng	33
26080	Phường Long Khánh	33
25441	Phường Minh Hưng	33
25220	Phường Phước Bình	33
25217	Phường Phước Long	33
26377	Phường Phước Tân	33
26017	Phường Tam Hiệp	33
26374	Phường Tam Phước	33
25993	Phường Trảng Dài	33
26041	Phường Trấn Biên	33
26188	Phường Tân Triều	33
26104	Phường Xuân Lập	33
25210	Phường Đồng Xoài	33
26383	Xã An Phước	33
26296	Xã An Viễn	33
25405	Xã Bom Bo	33
26254	Xã Bàu Hàm	33
26389	Xã Bình An	33
26278	Xã Bình Minh	33
25246	Xã Bình Tân	33
25222	Xã Bù Gia Mập	33
25396	Xã Bù Đăng	33
26341	Xã Cẩm Mỹ	33
26326	Xã Dầu Giây	33
26311	Xã Gia Kiệm	33
25309	Xã Hưng Phước	33
26281	Xã Hưng Thịnh	33
26227	Xã La Ngà	33
25255	Xã Long Hà	33
26413	Xã Long Phước	33
26368	Xã Long Thành	33
25303	Xã Lộc Hưng	33
25270	Xã Lộc Ninh	33
25292	Xã Lộc Quang	33
25294	Xã Lộc Thành	33
25280	Xã Lộc Thạnh	33
25279	Xã Lộc Tấn	33
25349	Xã Minh Đức	33
26122	Xã Nam Cát Tiên	33
25417	Xã Nghĩa Trung	33
25450	Xã Nha Bích	33
26485	Xã Nhơn Trạch	33
26221	Xã Phú Hòa	33
26158	Xã Phú Lâm	33
26173	Xã Phú Lý	33
25267	Xã Phú Nghĩa	33
25252	Xã Phú Riềng	33
25261	Xã Phú Trung	33
26215	Xã Phú Vinh	33
26503	Xã Phước An	33
25420	Xã Phước Sơn	33
26422	Xã Phước Thái	33
26362	Xã Sông Ray	33
26209	Xã Thanh Sơn	33
25308	Xã Thiện Hưng	33
25387	Xã Thuận Lợi	33
25402	Xã Thọ Sơn	33
26299	Xã Thống Nhất	33
26248	Xã Trảng Bom	33
26170	Xã Trị An	33
26134	Xã Tà Lài	33
26179	Xã Tân An	33
25345	Xã Tân Hưng	33
25357	Xã Tân Khai	33
25378	Xã Tân Lợi	33
26116	Xã Tân Phú	33
25351	Xã Tân Quan	33
25318	Xã Tân Tiến	33
26428	Xã Xuân Bắc	33
26446	Xã Xuân Hòa	33
26425	Xã Xuân Lộc	33
26458	Xã Xuân Phú	33
26332	Xã Xuân Quế	33
26434	Xã Xuân Thành	33
26359	Xã Xuân Đông	33
26347	Xã Xuân Đường	33
26461	Xã Xuân Định	33
25231	Xã Đa Kia	33
26119	Xã Đak Lua	33
25399	Xã Đak Nhau	33
25225	Xã Đăk Ơ	33
26491	Xã Đại Phước	33
26206	Xã Định Quán	33
25363	Xã Đồng Phú	33
25390	Xã Đồng Tâm	33
29954	Phường An Bình	34
28315	Phường Bình Xuân	34
28439	Phường Cai Lậy	34
29869	Phường Cao Lãnh	34
28306	Phường Gò Công	34
29955	Phường Hồng Ngự	34
28297	Phường Long Thuận	34
29884	Phường Mỹ Ngãi	34
28273	Phường Mỹ Phong	34
28435	Phường Mỹ Phước Tây	34
28261	Phường Mỹ Tho	34
29888	Phường Mỹ Trà	34
28477	Phường Nhị Quý	34
29905	Phường Sa Đéc	34
28729	Phường Sơn Qui	34
28436	Phường Thanh Hòa	34
29978	Phường Thường Lạc	34
28270	Phường Thới Sơn	34
28285	Phường Trung An	34
28249	Phường Đạo Thạnh	34
30019	Xã An Hòa	34
28429	Xã An Hữu	34
30028	Xã An Long	34
29944	Xã An Phước	34
28633	Xã An Thạnh Thủy	34
30085	Xã Ba Sao	34
30118	Xã Bình Hàng Trung	34
28648	Xã Bình Ninh	34
28471	Xã Bình Phú	34
30163	Xã Bình Thành	34
28564	Xã Bình Trưng	34
28519	Xã Châu Thành	34
28594	Xã Chợ Gạo	34
28360	Xã Cái Bè	34
28720	Xã Gia Thuận	34
28747	Xã Gò Công Đông	34
28501	Xã Hiệp Đức	34
30208	Xã Hòa Long	34
28336	Xã Hưng Thạnh	34
28366	Xã Hậu Mỹ	34
28393	Xã Hội Cư	34
28582	Xã Kim Sơn	34
30226	Xã Lai Vung	34
28687	Xã Long Bình	34
28537	Xã Long Hưng	34
29983	Xã Long Khánh	34
29992	Xã Long Phú Thuận	34
28504	Xã Long Tiên	34
28543	Xã Long Định	34
28615	Xã Lương Hòa Lạc	34
30169	Xã Lấp Vò	34
30178	Xã Mỹ An Hưng	34
30112	Xã Mỹ Hiệp	34
28414	Xã Mỹ Lợi	34
30055	Xã Mỹ Quí	34
28378	Xã Mỹ Thiện	34
28456	Xã Mỹ Thành	34
30076	Xã Mỹ Thọ	34
28603	Xã Mỹ Tịnh An	34
28405	Xã Mỹ Đức Tây	34
28516	Xã Ngũ Hiệp	34
30235	Xã Phong Hòa	34
30088	Xã Phong Mỹ	34
30025	Xã Phú Cường	34
30244	Xã Phú Hựu	34
28663	Xã Phú Thành	34
30034	Xã Phú Thọ	34
30043	Xã Phương Thịnh	34
30010	Xã Tam Nông	34
30130	Xã Thanh Bình	34
28426	Xã Thanh Hưng	34
30073	Xã Thanh Mỹ	34
30037	Xã Tháp Mười	34
29971	Xã Thường Phước	34
28444	Xã Thạnh Phú	34
30001	Xã Tràm Chim	34
30046	Xã Trường Xuân	34
30214	Xã Tân Dương	34
28702	Xã Tân Hòa	34
28525	Xã Tân Hương	34
29926	Xã Tân Hồng	34
29929	Xã Tân Hộ Cơ	34
30184	Xã Tân Khánh Trung	34
30154	Xã Tân Long	34
30253	Xã Tân Nhuận Đông	34
28468	Xã Tân Phú	34
30259	Xã Tân Phú Trung	34
28696	Xã Tân Phú Đông	34
28321	Xã Tân Phước 1	34
28327	Xã Tân Phước 2	34
28345	Xã Tân Phước 3	34
28627	Xã Tân Thuận Bình	34
29938	Xã Tân Thành	34
30157	Xã Tân Thạnh	34
28693	Xã Tân Thới	34
28738	Xã Tân Điền	34
28723	Xã Tân Đông	34
28651	Xã Vĩnh Bình	34
28678	Xã Vĩnh Hựu	34
28576	Xã Vĩnh Kim	34
30061	Xã Đốc Binh Kiều	34
28660	Xã Đồng Sơn	34
\.


--
-- Data for Name: address; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.address (id, street, ward_id) FROM stdin;
1	12 Tân Thuận Đông	27478
2	12 Tân Thuận Đông	27478
3	Lô B3, KCX Tân Thuận	27478
4	45 Nguyễn Hữu Thọ	26929
5	120 Điện Biên Phủ	27265
6	8 Võ Văn Kiệt	27286
7	250 Xa lộ Hà Nội	27475
8	77 Lũy Bán Bích	26824
9	13 Đường số 1	26929
10	16 Đường số 2	27286
11	19 Đường số 3	26824
12	22 Đường số 4	27139
13	25 Đường số 5	27013
14	28 Đường số 6	26803
15	31 Đường số 7	25760
16	34 Đường số 8	26740
17	37 Đường số 9	27265
18	40 Đường số 10	27475
19	43 Đường số 11	27097
20	46 Đường số 12	27349
53	18 Đường số 7, KCN Tân Tạo	26824
54	25 Đường số 3, KCX Tân Thuận	27478
55	90 Huỳnh Tấn Phát	27475
56	12 Lê Văn Lương	27265
57	301 Nguyễn Văn Linh	26929
58	45 Kinh Dương Vương	27286
59	18 Đường số 7, KCN Tân Tạo	26824
60	18 Đường số 7, KCN Tân Tạo	26824
61	25 Đường số 3, KCX Tân Thuận	27478
62	90 Huỳnh Tấn Phát	27475
63	301 Nguyễn Văn Linh	26929
64	301 Nguyễn Văn Linh	26929
65	45 Kinh Dương Vương	27286
66	45 Kinh Dương Vương	27286
67	66 Phạm Hùng	27265
\.


--
-- Data for Name: company; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.company (id, legal_name, tax_code, workforce_size, status, address_id, activated_at) FROM stdin;
1	Công ty An Phát (Demo)	0900001011	120	ACTIVE	1	2026-11-23 17:03:47.394435+07
2	Công ty TNHH Điện tử Sao Việt	0310002037	250	ACTIVE	4	2026-11-01 09:00:00+07
3	Công ty CP May mặc Phương Đông	0310002074	800	ACTIVE	5	2026-11-02 09:00:00+07
4	Công ty TNHH Logistics Hưng Thịnh	0310002111	150	ACTIVE	6	2026-11-03 09:00:00+07
5	Công ty CP Công nghệ Bình Minh	0310002148	90	ACTIVE	7	2026-11-04 09:00:00+07
6	Công ty TNHH Bao bì Tân Tiến	0310002185	300	DISABLED	8	2026-11-05 09:00:00+07
31	Công ty CP Dệt may Hòa Bình	0311000701	420	ACTIVE	53	2026-05-05 09:00:00+07
32	Công ty TNHH Điện tử Minh Quang	0311000802	150	ACTIVE	54	2026-10-28 09:00:00+07
33	Công ty CP Logistics Đại Dương	0311000903	220	ACTIVE	55	2026-11-05 09:00:00+07
34	Công ty TNHH Cơ khí Thành Công	0311001004	90	ACTIVE	56	2026-11-15 09:00:00+07
35	Công ty CP Thực phẩm Phú Thịnh	0311001105	300	ACTIVE	57	2026-06-20 09:00:00+07
36	Công ty TNHH Nhựa Việt Úc	0311001206	180	ACTIVE	58	2026-02-25 09:00:00+07
\.


--
-- Data for Name: department; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.department (id, name, company_id) FROM stdin;
1	Ban giám đốc	1
2	Sản xuất	1
3	Kỹ thuật	1
4	Hành chính nhân sự	1
5	Kinh doanh	1
6	Kho vận	1
7	Chưa phân loại	2
8	Chưa phân loại	3
9	Chưa phân loại	4
10	Chưa phân loại	5
11	Chưa phân loại	6
84	Chưa phân loại	31
85	Sản xuất	31
86	Văn phòng	31
87	Chưa phân loại	32
88	Sản xuất	32
89	Văn phòng	32
90	Chưa phân loại	33
91	Sản xuất	33
92	Văn phòng	33
93	Chưa phân loại	34
94	Sản xuất	34
95	Văn phòng	34
96	Chưa phân loại	35
97	Sản xuất	35
98	Văn phòng	35
99	Chưa phân loại	36
100	Sản xuất	36
101	Văn phòng	36
\.


--
-- Data for Name: employee; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.employee (id, employee_code, full_name, phone, company_id, department_id) FROM stdin;
1	ADMIN-01	Nguyễn Minh	0909123456	1	1
2	NV001	Vũ Hoàng Hà	0910007919	1	2
3	NV002	Lê Quốc Lan	0910015838	1	2
4	NV003	Đặng Bảo Quân	0910023757	1	2
5	NV004	Hoàng Minh Vy	0910031676	1	2
6	NV005	Đỗ Thanh Dũng	0910039595	1	2
7	NV006	Phan Đức Hùng	0910047514	1	2
8	NV007	Trần Thị Nam	0910055433	1	2
9	NV008	Võ Ngọc Trang	0910063352	1	2
10	NV009	Phạm Thu Bình	0910071271	1	2
11	NV010	Bùi Văn Hải	0910079190	1	2
12	NV011	Huỳnh Hoàng Long	0910087109	1	2
13	NV012	Nguyễn Quốc Sơn	0910095028	1	2
14	NV013	Vũ Bảo Yến	0910102947	1	3
15	NV014	Lê Minh Giang	0910110866	1	3
16	NV015	Đặng Thanh Khánh	0910118785	1	3
17	NV016	Hoàng Đức Phúc	0910126704	1	3
18	NV017	Đỗ Thị Tuấn	0910134623	1	3
19	NV018	Phan Ngọc Chi	0910142542	1	3
20	NV019	Trần Thu Hạnh	0910150461	1	3
21	NV020	Võ Văn Mai	0910158380	1	3
22	NV021	Phạm Hoàng Tâm	0910166299	1	3
23	NV022	Bùi Quốc An	0910174218	1	3
24	NV023	Huỳnh Bảo Hà	0910182137	1	3
25	NV024	Nguyễn Minh Lan	0910190056	1	3
26	NV025	Vũ Thanh Quân	0910197975	1	4
27	NV026	Lê Đức Vy	0910205894	1	4
28	NV027	Đặng Thị Dũng	0910213813	1	4
29	NV028	Hoàng Ngọc Hùng	0910221732	1	4
30	NV029	Đỗ Thu Nam	0910229651	1	4
31	NV030	Phan Văn Trang	0910237570	1	4
32	NV031	Trần Hoàng Bình	0910245489	1	4
33	NV032	Võ Quốc Hải	0910253408	1	4
34	NV033	Phạm Bảo Long	0910261327	1	4
35	NV034	Bùi Minh Sơn	0910269246	1	4
36	NV035	Huỳnh Thanh Yến	0910277165	1	4
37	NV036	Nguyễn Đức Giang	0910285084	1	4
38	NV037	Vũ Thị Khánh	0910293003	1	5
39	NV038	Lê Ngọc Phúc	0910300922	1	5
40	NV039	Đặng Thu Tuấn	0910308841	1	5
41	NV040	Hoàng Văn Chi	0910316760	1	5
42	NV041	Đỗ Hoàng Hạnh	0910324679	1	5
43	NV042	Phan Quốc Mai	0910332598	1	5
44	NV043	Trần Bảo Tâm	0910340517	1	5
45	NV044	Võ Minh An	0910348436	1	5
46	NV045	Phạm Thanh Hà	0910356355	1	5
47	NV046	Bùi Đức Lan	0910364274	1	5
48	NV047	Huỳnh Thị Quân	0910372193	1	5
49	NV048	Nguyễn Ngọc Vy	0910380112	1	5
50	NV049	Vũ Thu Dũng	0910388031	1	6
51	NV050	Lê Văn Hùng	0910395950	1	6
52	NV051	Đặng Hoàng Nam	0910403869	1	6
53	NV052	Hoàng Quốc Trang	0910411788	1	6
54	NV053	Đỗ Bảo Bình	0910419707	1	6
55	NV054	Phan Minh Hải	0910427626	1	6
56	NV055	Trần Thanh Long	0910435545	1	6
57	NV056	Võ Đức Sơn	0910443464	1	6
58	NV057	Phạm Thị Yến	0910451383	1	6
59	NV058	Bùi Ngọc Giang	0910459302	1	6
60	NV059	Huỳnh Thu Khánh	0910467221	1	6
61	NV060	Nguyễn Văn Phúc	0910475140	1	6
62	ADMIN-01	Lê Quốc Bảo	0920000313	2	7
63	NV001	Lê Thị Oanh	0830001001	2	7
64	NV002	Phạm Minh Sang	0830001002	2	7
65	NV003	Hoàng Ngọc Linh	0830001003	2	7
66	NV004	Phan Văn Phong	0830001004	2	7
67	NV005	Nguyễn Thị Hòa	0830001005	2	7
68	NV006	Trần Minh Nhân	0830001006	2	7
69	NV007	Lê Ngọc Quyên	0830001007	2	7
70	NV008	Phạm Văn Kiên	0830001008	2	7
71	NV009	Hoàng Thị Oanh	0830001009	2	7
72	NV010	Phan Minh Sang	0830001010	2	7
73	NV011	Nguyễn Ngọc Linh	0830001011	2	7
74	NV012	Trần Văn Phong	0830001012	2	7
75	ADMIN-01	Phạm Thu Hà	0920000626	3	8
76	NV001	Phạm Thị Phong	0830002001	3	8
77	NV002	Hoàng Minh Hòa	0830002002	3	8
78	NV003	Phan Ngọc Nhân	0830002003	3	8
79	NV004	Nguyễn Văn Quyên	0830002004	3	8
80	NV005	Trần Thị Kiên	0830002005	3	8
81	NV006	Lê Minh Oanh	0830002006	3	8
82	NV007	Phạm Ngọc Sang	0830002007	3	8
83	NV008	Hoàng Văn Linh	0830002008	3	8
84	NV009	Phan Thị Phong	0830002009	3	8
85	NV010	Nguyễn Minh Hòa	0830002010	3	8
86	NV011	Trần Ngọc Nhân	0830002011	3	8
87	NV012	Lê Văn Quyên	0830002012	3	8
88	ADMIN-01	Võ Thanh Tùng	0920000939	4	9
89	NV001	Hoàng Thị Quyên	0830003001	4	9
90	NV002	Phan Minh Kiên	0830003002	4	9
91	NV003	Nguyễn Ngọc Oanh	0830003003	4	9
92	NV004	Trần Văn Sang	0830003004	4	9
93	NV005	Lê Thị Linh	0830003005	4	9
94	NV006	Phạm Minh Phong	0830003006	4	9
95	NV007	Hoàng Ngọc Hòa	0830003007	4	9
96	NV008	Phan Văn Nhân	0830003008	4	9
97	NV009	Nguyễn Thị Quyên	0830003009	4	9
98	NV010	Trần Minh Kiên	0830003010	4	9
99	NV011	Lê Ngọc Oanh	0830003011	4	9
100	NV012	Phạm Văn Sang	0830003012	4	9
101	ADMIN-01	Đặng Ngọc Lan	0920001252	5	10
102	NV001	Phan Thị Sang	0830004001	5	10
103	NV002	Nguyễn Minh Linh	0830004002	5	10
104	NV003	Trần Ngọc Phong	0830004003	5	10
105	NV004	Lê Văn Hòa	0830004004	5	10
106	NV005	Phạm Thị Nhân	0830004005	5	10
107	NV006	Hoàng Minh Quyên	0830004006	5	10
108	NV007	Phan Ngọc Kiên	0830004007	5	10
109	NV008	Nguyễn Văn Oanh	0830004008	5	10
110	NV009	Trần Thị Sang	0830004009	5	10
111	NV010	Lê Minh Linh	0830004010	5	10
112	NV011	Phạm Ngọc Phong	0830004011	5	10
113	NV012	Hoàng Văn Hòa	0830004012	5	10
114	ADMIN-01	Bùi Đức Huy	0920001565	6	11
115	NV001	Nguyễn Thị Hòa	0830005001	6	11
116	NV002	Trần Minh Nhân	0830005002	6	11
117	NV003	Lê Ngọc Quyên	0830005003	6	11
118	NV004	Phạm Văn Kiên	0830005004	6	11
119	NV005	Hoàng Thị Oanh	0830005005	6	11
120	NV006	Phan Minh Sang	0830005006	6	11
121	NV007	Nguyễn Ngọc Linh	0830005007	6	11
122	NV008	Trần Văn Phong	0830005008	6	11
123	NV009	Lê Thị Hòa	0830005009	6	11
124	NV010	Phạm Minh Nhân	0830005010	6	11
125	NV011	Hoàng Ngọc Quyên	0830005011	6	11
126	NV012	Phan Văn Kiên	0830005012	6	11
311	ADMIN-01	Lý Thanh Hải	0907000701	31	86
312	NV001	Bùi Minh Sơn	0900007001	31	85
313	NV002	Đỗ Quốc Bình	0900007002	31	85
314	NV003	Hồ Văn Khoa	0900007003	31	86
315	NV004	Ngô Ngọc Quân	0900007004	31	85
316	NV005	Nguyễn Thu An	0900007005	31	85
317	NV006	Trần Thị Hạnh	0900007006	31	86
318	NV007	Lê Thanh Phúc	0900007007	31	85
319	NV008	Phạm Hữu Vy	0900007008	31	85
320	NV009	Hoàng Minh Giang	0900007009	31	86
321	NV010	Phan Quốc Oanh	0900007010	31	85
322	NV011	Vũ Văn Uyên	0900007011	31	85
323	NV012	Đặng Ngọc Dũng	0900007012	31	86
324	ADMIN-01	Phạm Minh Quang	0907000802	32	89
325	NV001	Đỗ Ngọc Tâm	0900008001	32	88
326	NV002	Hồ Thu Châu	0900008002	32	88
327	NV003	Ngô Thị Linh	0900008003	32	89
328	NV004	Nguyễn Thanh Sơn	0900008004	32	88
329	NV005	Trần Hữu Bình	0900008005	32	88
330	NV006	Lê Minh Khoa	0900008006	32	89
331	ADMIN-01	Trịnh Bảo Ngọc	0907000903	33	92
332	NV001	Hồ Thanh Uyên	0900009001	33	91
333	NV002	Ngô Hữu Dũng	0900009002	33	91
334	NV003	Nguyễn Minh Nam	0900009003	33	92
335	NV004	Trần Quốc Tâm	0900009004	33	91
336	NV005	Lê Văn Châu	0900009005	33	91
337	NV006	Phạm Ngọc Linh	0900009006	33	92
338	ADMIN-01	Đoàn Văn Thành	0907001004	34	95
339	NV001	Ngô Quốc Vy	0900010001	34	94
340	NV002	Nguyễn Văn Giang	0900010002	34	94
341	NV003	Trần Ngọc Oanh	0900010003	34	95
342	NV004	Lê Thu Uyên	0900010004	34	94
343	ADMIN-01	Mai Thị Phương	0907001105	35	98
344	NV001	Nguyễn Thu An	0900011001	35	97
345	NV002	Trần Thị Hạnh	0900011002	35	97
346	NV003	Lê Thanh Phúc	0900011003	35	98
347	NV004	Phạm Hữu Vy	0900011004	35	97
348	NV005	Hoàng Minh Giang	0900011005	35	97
349	NV006	Phan Quốc Oanh	0900011006	35	98
350	ADMIN-01	Hồ Quang Việt	0907001206	36	101
351	NV001	Trần Hữu Bình	0900012001	36	100
352	NV002	Lê Minh Khoa	0900012002	36	100
353	NV003	Phạm Quốc Quân	0900012003	36	101
354	NV004	Hoàng Văn An	0900012004	36	100
355	NV005	Phan Ngọc Hạnh	0900012005	36	100
356	NV006	Vũ Thu Phúc	0900012006	36	101
\.


--
-- Data for Name: supplier; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.supplier (id, legal_name, tax_code, display_name, min_capacity, max_capacity, serves_vegetarian, food_safety_cert_expiry, status, food_safety_cert_issued_on, food_safety_cert_file_key, food_safety_cert_file_name, verified_at, avatar_file_key, avatar_file_name, business_contact, daily_output, preparation_lead_time_hours, serves_savory, search_text) FROM stdin;
1	Công ty Bếp Phúc Lộc (Demo)	0800001011	Bếp Phúc Lộc (Demo)	50	500	t	2028-06-01	VERIFIED	2025-06-01	\N	\N	2026-11-23 17:03:48.496975+07	\N	\N	Trần Hoa - 0909 123 456	1500	24	t	bep phuc loc (demo) cong ty bep phuc loc (demo)
2	Công ty TNHH Bếp Xanh Sài Gòn	0810001053	Bếp Xanh Sài Gòn	50	400	t	2028-02-15	VERIFIED	2025-02-15	\N	\N	2026-11-06 10:00:00+07	\N	\N	Hotline 028 38004111	400	24	t	bep xanh sai gon cong ty tnhh bep xanh sai gon
3	Công ty TNHH Suất Ăn Minh Châu	0810001106	Suất Ăn Minh Châu	100	1200	f	2028-03-15	VERIFIED	2025-03-15	\N	\N	2026-11-07 10:00:00+07	\N	\N	Hotline 028 38008222	1200	24	t	suat an minh chau cong ty tnhh suat an minh chau
4	Công ty TNHH Bếp Cơm Nhà Lành	0810001159	Bếp Cơm Nhà Lành	30	200	t	2028-04-15	VERIFIED	2025-04-15	\N	\N	2026-11-08 10:00:00+07	\N	\N	Hotline 028 38012333	200	24	t	bep com nha lanh cong ty tnhh bep com nha lanh
5	Công ty TNHH Ẩm Thực Hương Quê	0810001212	Ẩm Thực Hương Quê	80	600	t	2028-05-15	VERIFIED	2025-05-15	\N	\N	2026-11-09 10:00:00+07	\N	\N	Hotline 028 38016444	600	24	t	am thuc huong que cong ty tnhh am thuc huong que
6	Công ty TNHH Bếp Việt Tâm	0810001265	Bếp Việt Tâm	200	2000	f	2028-06-15	VERIFIED	2025-06-15	\N	\N	2026-11-10 10:00:00+07	\N	\N	Hotline 028 38020555	2000	24	t	bep viet tam cong ty tnhh bep viet tam
7	Công ty TNHH Suất Ăn Công Nghiệp Tân Phú	0810001318	Suất Ăn Công Nghiệp Tân Phú	300	3000	f	2028-07-15	VERIFIED	2025-07-15	\N	\N	2026-11-11 10:00:00+07	\N	\N	Hotline 028 38024666	3000	24	t	suat an cong nghiep tan phu cong ty tnhh suat an cong nghiep tan phu
8	Công ty TNHH Bếp Chay An Lạc	0810001371	Bếp Chay An Lạc	20	150	t	2028-08-15	VERIFIED	2025-08-15	\N	\N	2026-11-12 10:00:00+07	\N	\N	Hotline 028 38028777	150	24	f	bep chay an lac cong ty tnhh bep chay an lac
9	Công ty TNHH Ẩm Thực Phương Nam	0810001424	Ẩm Thực Phương Nam	100	800	t	2028-09-15	VERIFIED	2025-09-15	\N	\N	2026-11-13 10:00:00+07	\N	\N	Hotline 028 38032888	800	24	t	am thuc phuong nam cong ty tnhh am thuc phuong nam
10	Công ty TNHH Bếp Ngon Mỗi Ngày	0810001477	Bếp Ngon Mỗi Ngày	50	500	f	2028-01-15	VERIFIED	2025-01-15	\N	\N	2026-11-14 10:00:00+07	\N	\N	Hotline 028 38036999	500	24	t	bep ngon moi ngay cong ty tnhh bep ngon moi ngay
11	Công ty TNHH Cơm Văn Phòng Hạnh Phúc	0810001530	Cơm Văn Phòng Hạnh Phúc	30	250	t	2028-02-15	VERIFIED	2025-02-15	\N	\N	2026-11-15 10:00:00+07	\N	\N	Hotline 028 38041110	250	24	t	com van phong hanh phuc cong ty tnhh com van phong hanh phuc
12	Công ty TNHH Bếp Thủ Đức Xanh	0810001583	Bếp Thủ Đức Xanh	60	500	t	2028-03-15	PENDING_VERIFICATION	2025-03-15	\N	\N	\N	\N	\N	Hotline 028 38045221	500	24	t	bep thu duc xanh cong ty tnhh bep thu duc xanh
13	Công ty TNHH Suất Ăn Đông Á	0810001636	Suất Ăn Đông Á	150	1500	f	2028-04-15	PENDING_VERIFICATION	2025-04-15	\N	\N	\N	\N	\N	Hotline 028 38049332	1500	24	t	suat an dong a cong ty tnhh suat an dong a
14	Công ty TNHH Bếp Sen Vàng	0810001714	Bếp Sen Vàng	50	600	t	2028-09-30	PENDING_VERIFICATION	2025-09-30	\N	\N	\N	\N	\N	Hotline 028 38110714	600	24	t	bep sen vang cong ty tnhh bep sen vang
\.


--
-- Data for Name: user_account; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.user_account (id, account_type, email, password_hash, full_name, phone, status, role, employee_id, supplier_id, failed_login_count, locked_until) FROM stdin;
2	COMPANY	congty.demo@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Nguyễn Minh	0909123456	ACTIVE	COMPANY_ADMIN	1	\N	0	\N
3	SUPPLIER	bep.demo@example.test	$2a$10$6rlQ34Pl.SNbN3p3fy5UvOkrwvtlJGdr.VadHiBLce5ty.HAXgZwu	Trần Hoa	0909123456	ACTIVE	\N	\N	1	0	\N
4	COMPANY	nv001.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Vũ Hoàng Hà	0910007919	ACTIVE	EMPLOYEE	2	\N	0	\N
5	COMPANY	nv002.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Lê Quốc Lan	0910015838	ACTIVE	EMPLOYEE	3	\N	0	\N
6	COMPANY	nv003.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Đặng Bảo Quân	0910023757	ACTIVE	EMPLOYEE	4	\N	0	\N
7	COMPANY	nv004.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Hoàng Minh Vy	0910031676	ACTIVE	EMPLOYEE	5	\N	0	\N
8	COMPANY	nv005.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Đỗ Thanh Dũng	0910039595	ACTIVE	EMPLOYEE	6	\N	0	\N
9	COMPANY	nv006.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Phan Đức Hùng	0910047514	ACTIVE	EMPLOYEE	7	\N	0	\N
10	COMPANY	nv007.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Trần Thị Nam	0910055433	ACTIVE	EMPLOYEE	8	\N	0	\N
11	COMPANY	nv008.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Võ Ngọc Trang	0910063352	ACTIVE	EMPLOYEE	9	\N	0	\N
12	COMPANY	nv009.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Phạm Thu Bình	0910071271	ACTIVE	EMPLOYEE	10	\N	0	\N
13	COMPANY	nv010.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Bùi Văn Hải	0910079190	ACTIVE	EMPLOYEE	11	\N	0	\N
14	COMPANY	nv011.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Huỳnh Hoàng Long	0910087109	ACTIVE	EMPLOYEE	12	\N	0	\N
15	COMPANY	nv012.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Nguyễn Quốc Sơn	0910095028	ACTIVE	EMPLOYEE	13	\N	0	\N
16	COMPANY	nv013.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Vũ Bảo Yến	0910102947	ACTIVE	EMPLOYEE	14	\N	0	\N
17	COMPANY	nv014.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Lê Minh Giang	0910110866	ACTIVE	EMPLOYEE	15	\N	0	\N
18	COMPANY	nv015.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Đặng Thanh Khánh	0910118785	ACTIVE	EMPLOYEE	16	\N	0	\N
19	COMPANY	nv016.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Hoàng Đức Phúc	0910126704	ACTIVE	EMPLOYEE	17	\N	0	\N
20	COMPANY	nv017.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Đỗ Thị Tuấn	0910134623	ACTIVE	EMPLOYEE	18	\N	0	\N
21	COMPANY	nv018.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Phan Ngọc Chi	0910142542	ACTIVE	EMPLOYEE	19	\N	0	\N
22	COMPANY	nv019.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Trần Thu Hạnh	0910150461	ACTIVE	EMPLOYEE	20	\N	0	\N
23	COMPANY	nv020.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Võ Văn Mai	0910158380	ACTIVE	EMPLOYEE	21	\N	0	\N
24	COMPANY	nv021.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Phạm Hoàng Tâm	0910166299	ACTIVE	EMPLOYEE	22	\N	0	\N
25	COMPANY	nv022.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Bùi Quốc An	0910174218	ACTIVE	EMPLOYEE	23	\N	0	\N
26	COMPANY	nv023.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Huỳnh Bảo Hà	0910182137	ACTIVE	EMPLOYEE	24	\N	0	\N
27	COMPANY	nv024.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Nguyễn Minh Lan	0910190056	ACTIVE	EMPLOYEE	25	\N	0	\N
28	COMPANY	nv025.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Vũ Thanh Quân	0910197975	ACTIVE	EMPLOYEE	26	\N	0	\N
29	COMPANY	nv026.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Lê Đức Vy	0910205894	ACTIVE	EMPLOYEE	27	\N	0	\N
30	COMPANY	nv027.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Đặng Thị Dũng	0910213813	ACTIVE	EMPLOYEE	28	\N	0	\N
31	COMPANY	nv028.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Hoàng Ngọc Hùng	0910221732	ACTIVE	EMPLOYEE	29	\N	0	\N
32	COMPANY	nv029.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Đỗ Thu Nam	0910229651	ACTIVE	EMPLOYEE	30	\N	0	\N
33	COMPANY	nv030.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Phan Văn Trang	0910237570	ACTIVE	EMPLOYEE	31	\N	0	\N
34	COMPANY	nv031.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Trần Hoàng Bình	0910245489	ACTIVE	EMPLOYEE	32	\N	0	\N
35	COMPANY	nv032.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Võ Quốc Hải	0910253408	ACTIVE	EMPLOYEE	33	\N	0	\N
36	COMPANY	nv033.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Phạm Bảo Long	0910261327	ACTIVE	EMPLOYEE	34	\N	0	\N
37	COMPANY	nv034.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Bùi Minh Sơn	0910269246	ACTIVE	EMPLOYEE	35	\N	0	\N
38	COMPANY	nv035.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Huỳnh Thanh Yến	0910277165	ACTIVE	EMPLOYEE	36	\N	0	\N
39	COMPANY	nv036.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Nguyễn Đức Giang	0910285084	ACTIVE	EMPLOYEE	37	\N	0	\N
40	COMPANY	nv037.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Vũ Thị Khánh	0910293003	ACTIVE	EMPLOYEE	38	\N	0	\N
41	COMPANY	nv038.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Lê Ngọc Phúc	0910300922	ACTIVE	EMPLOYEE	39	\N	0	\N
42	COMPANY	nv039.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Đặng Thu Tuấn	0910308841	ACTIVE	EMPLOYEE	40	\N	0	\N
43	COMPANY	nv040.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Hoàng Văn Chi	0910316760	ACTIVE	EMPLOYEE	41	\N	0	\N
44	COMPANY	nv041.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Đỗ Hoàng Hạnh	0910324679	ACTIVE	EMPLOYEE	42	\N	0	\N
45	COMPANY	nv042.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Phan Quốc Mai	0910332598	ACTIVE	EMPLOYEE	43	\N	0	\N
46	COMPANY	nv043.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Trần Bảo Tâm	0910340517	ACTIVE	EMPLOYEE	44	\N	0	\N
47	COMPANY	nv044.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Võ Minh An	0910348436	ACTIVE	EMPLOYEE	45	\N	0	\N
48	COMPANY	nv045.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Phạm Thanh Hà	0910356355	ACTIVE	EMPLOYEE	46	\N	0	\N
49	COMPANY	nv046.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Bùi Đức Lan	0910364274	ACTIVE	EMPLOYEE	47	\N	0	\N
50	COMPANY	nv047.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Huỳnh Thị Quân	0910372193	ACTIVE	EMPLOYEE	48	\N	0	\N
51	COMPANY	nv048.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Nguyễn Ngọc Vy	0910380112	ACTIVE	EMPLOYEE	49	\N	0	\N
52	COMPANY	nv049.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Vũ Thu Dũng	0910388031	ACTIVE	EMPLOYEE	50	\N	0	\N
53	COMPANY	nv050.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Lê Văn Hùng	0910395950	ACTIVE	EMPLOYEE	51	\N	0	\N
54	COMPANY	nv051.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Đặng Hoàng Nam	0910403869	ACTIVE	EMPLOYEE	52	\N	0	\N
55	COMPANY	nv052.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Hoàng Quốc Trang	0910411788	ACTIVE	EMPLOYEE	53	\N	0	\N
56	COMPANY	nv053.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Đỗ Bảo Bình	0910419707	ACTIVE	EMPLOYEE	54	\N	0	\N
57	COMPANY	nv054.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Phan Minh Hải	0910427626	ACTIVE	EMPLOYEE	55	\N	0	\N
58	COMPANY	nv055.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Trần Thanh Long	0910435545	ACTIVE	EMPLOYEE	56	\N	0	\N
59	COMPANY	nv056.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Võ Đức Sơn	0910443464	ACTIVE	EMPLOYEE	57	\N	0	\N
60	COMPANY	nv057.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Phạm Thị Yến	0910451383	ACTIVE	EMPLOYEE	58	\N	0	\N
61	COMPANY	nv058.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Bùi Ngọc Giang	0910459302	ACTIVE	EMPLOYEE	59	\N	0	\N
62	COMPANY	nv059.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Huỳnh Thu Khánh	0910467221	PENDING_ACTIVATION	EMPLOYEE	60	\N	0	\N
63	COMPANY	nv060.anphat@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Nguyễn Văn Phúc	0910475140	PENDING_ACTIVATION	EMPLOYEE	61	\N	0	\N
64	COMPANY	congty2.demo@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Lê Quốc Bảo	0920000313	ACTIVE	COMPANY_ADMIN	62	\N	0	\N
65	COMPANY	nv001.congty2@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Lê Thị Oanh	0830001001	ACTIVE	EMPLOYEE	63	\N	0	\N
66	COMPANY	nv002.congty2@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Phạm Minh Sang	0830001002	ACTIVE	EMPLOYEE	64	\N	0	\N
67	COMPANY	nv003.congty2@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Hoàng Ngọc Linh	0830001003	ACTIVE	EMPLOYEE	65	\N	0	\N
68	COMPANY	nv004.congty2@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Phan Văn Phong	0830001004	ACTIVE	EMPLOYEE	66	\N	0	\N
69	COMPANY	nv005.congty2@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Nguyễn Thị Hòa	0830001005	ACTIVE	EMPLOYEE	67	\N	0	\N
70	COMPANY	nv006.congty2@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Trần Minh Nhân	0830001006	ACTIVE	EMPLOYEE	68	\N	0	\N
71	COMPANY	nv007.congty2@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Lê Ngọc Quyên	0830001007	ACTIVE	EMPLOYEE	69	\N	0	\N
72	COMPANY	nv008.congty2@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Phạm Văn Kiên	0830001008	ACTIVE	EMPLOYEE	70	\N	0	\N
73	COMPANY	nv009.congty2@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Hoàng Thị Oanh	0830001009	ACTIVE	EMPLOYEE	71	\N	0	\N
74	COMPANY	nv010.congty2@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Phan Minh Sang	0830001010	ACTIVE	EMPLOYEE	72	\N	0	\N
75	COMPANY	nv011.congty2@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Nguyễn Ngọc Linh	0830001011	ACTIVE	EMPLOYEE	73	\N	0	\N
76	COMPANY	nv012.congty2@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Trần Văn Phong	0830001012	ACTIVE	EMPLOYEE	74	\N	0	\N
77	COMPANY	congty3.demo@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Phạm Thu Hà	0920000626	ACTIVE	COMPANY_ADMIN	75	\N	0	\N
78	COMPANY	nv001.congty3@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Phạm Thị Phong	0830002001	ACTIVE	EMPLOYEE	76	\N	0	\N
79	COMPANY	nv002.congty3@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Hoàng Minh Hòa	0830002002	ACTIVE	EMPLOYEE	77	\N	0	\N
80	COMPANY	nv003.congty3@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Phan Ngọc Nhân	0830002003	ACTIVE	EMPLOYEE	78	\N	0	\N
371	SUPPLIER	bep14.demo@example.test	$2a$10$6rlQ34Pl.SNbN3p3fy5UvOkrwvtlJGdr.VadHiBLce5ty.HAXgZwu	Lâm Thị Sen	0740001714	ACTIVE	\N	\N	14	0	\N
81	COMPANY	nv004.congty3@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Nguyễn Văn Quyên	0830002004	ACTIVE	EMPLOYEE	79	\N	0	\N
82	COMPANY	nv005.congty3@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Trần Thị Kiên	0830002005	ACTIVE	EMPLOYEE	80	\N	0	\N
83	COMPANY	nv006.congty3@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Lê Minh Oanh	0830002006	ACTIVE	EMPLOYEE	81	\N	0	\N
84	COMPANY	nv007.congty3@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Phạm Ngọc Sang	0830002007	ACTIVE	EMPLOYEE	82	\N	0	\N
85	COMPANY	nv008.congty3@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Hoàng Văn Linh	0830002008	ACTIVE	EMPLOYEE	83	\N	0	\N
86	COMPANY	nv009.congty3@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Phan Thị Phong	0830002009	ACTIVE	EMPLOYEE	84	\N	0	\N
87	COMPANY	nv010.congty3@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Nguyễn Minh Hòa	0830002010	ACTIVE	EMPLOYEE	85	\N	0	\N
88	COMPANY	nv011.congty3@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Trần Ngọc Nhân	0830002011	ACTIVE	EMPLOYEE	86	\N	0	\N
89	COMPANY	nv012.congty3@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Lê Văn Quyên	0830002012	ACTIVE	EMPLOYEE	87	\N	0	\N
90	COMPANY	congty4.demo@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Võ Thanh Tùng	0920000939	ACTIVE	COMPANY_ADMIN	88	\N	0	\N
91	COMPANY	nv001.congty4@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Hoàng Thị Quyên	0830003001	ACTIVE	EMPLOYEE	89	\N	0	\N
92	COMPANY	nv002.congty4@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Phan Minh Kiên	0830003002	ACTIVE	EMPLOYEE	90	\N	0	\N
93	COMPANY	nv003.congty4@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Nguyễn Ngọc Oanh	0830003003	ACTIVE	EMPLOYEE	91	\N	0	\N
94	COMPANY	nv004.congty4@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Trần Văn Sang	0830003004	ACTIVE	EMPLOYEE	92	\N	0	\N
95	COMPANY	nv005.congty4@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Lê Thị Linh	0830003005	ACTIVE	EMPLOYEE	93	\N	0	\N
96	COMPANY	nv006.congty4@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Phạm Minh Phong	0830003006	ACTIVE	EMPLOYEE	94	\N	0	\N
97	COMPANY	nv007.congty4@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Hoàng Ngọc Hòa	0830003007	ACTIVE	EMPLOYEE	95	\N	0	\N
98	COMPANY	nv008.congty4@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Phan Văn Nhân	0830003008	ACTIVE	EMPLOYEE	96	\N	0	\N
99	COMPANY	nv009.congty4@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Nguyễn Thị Quyên	0830003009	ACTIVE	EMPLOYEE	97	\N	0	\N
100	COMPANY	nv010.congty4@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Trần Minh Kiên	0830003010	ACTIVE	EMPLOYEE	98	\N	0	\N
101	COMPANY	nv011.congty4@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Lê Ngọc Oanh	0830003011	ACTIVE	EMPLOYEE	99	\N	0	\N
102	COMPANY	nv012.congty4@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Phạm Văn Sang	0830003012	ACTIVE	EMPLOYEE	100	\N	0	\N
103	COMPANY	congty5.demo@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Đặng Ngọc Lan	0920001252	ACTIVE	COMPANY_ADMIN	101	\N	0	\N
104	COMPANY	nv001.congty5@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Phan Thị Sang	0830004001	ACTIVE	EMPLOYEE	102	\N	0	\N
105	COMPANY	nv002.congty5@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Nguyễn Minh Linh	0830004002	ACTIVE	EMPLOYEE	103	\N	0	\N
106	COMPANY	nv003.congty5@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Trần Ngọc Phong	0830004003	ACTIVE	EMPLOYEE	104	\N	0	\N
107	COMPANY	nv004.congty5@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Lê Văn Hòa	0830004004	ACTIVE	EMPLOYEE	105	\N	0	\N
108	COMPANY	nv005.congty5@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Phạm Thị Nhân	0830004005	ACTIVE	EMPLOYEE	106	\N	0	\N
109	COMPANY	nv006.congty5@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Hoàng Minh Quyên	0830004006	ACTIVE	EMPLOYEE	107	\N	0	\N
110	COMPANY	nv007.congty5@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Phan Ngọc Kiên	0830004007	ACTIVE	EMPLOYEE	108	\N	0	\N
111	COMPANY	nv008.congty5@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Nguyễn Văn Oanh	0830004008	ACTIVE	EMPLOYEE	109	\N	0	\N
112	COMPANY	nv009.congty5@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Trần Thị Sang	0830004009	ACTIVE	EMPLOYEE	110	\N	0	\N
113	COMPANY	nv010.congty5@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Lê Minh Linh	0830004010	ACTIVE	EMPLOYEE	111	\N	0	\N
114	COMPANY	nv011.congty5@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Phạm Ngọc Phong	0830004011	ACTIVE	EMPLOYEE	112	\N	0	\N
115	COMPANY	nv012.congty5@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Hoàng Văn Hòa	0830004012	ACTIVE	EMPLOYEE	113	\N	0	\N
116	COMPANY	congty6.demo@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Bùi Đức Huy	0920001565	ACTIVE	COMPANY_ADMIN	114	\N	0	\N
117	COMPANY	nv001.congty6@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Nguyễn Thị Hòa	0830005001	ACTIVE	EMPLOYEE	115	\N	0	\N
118	COMPANY	nv002.congty6@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Trần Minh Nhân	0830005002	ACTIVE	EMPLOYEE	116	\N	0	\N
119	COMPANY	nv003.congty6@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Lê Ngọc Quyên	0830005003	ACTIVE	EMPLOYEE	117	\N	0	\N
120	COMPANY	nv004.congty6@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Phạm Văn Kiên	0830005004	ACTIVE	EMPLOYEE	118	\N	0	\N
121	COMPANY	nv005.congty6@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Hoàng Thị Oanh	0830005005	ACTIVE	EMPLOYEE	119	\N	0	\N
122	COMPANY	nv006.congty6@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Phan Minh Sang	0830005006	ACTIVE	EMPLOYEE	120	\N	0	\N
123	COMPANY	nv007.congty6@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Nguyễn Ngọc Linh	0830005007	ACTIVE	EMPLOYEE	121	\N	0	\N
124	COMPANY	nv008.congty6@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Trần Văn Phong	0830005008	ACTIVE	EMPLOYEE	122	\N	0	\N
125	COMPANY	nv009.congty6@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Lê Thị Hòa	0830005009	ACTIVE	EMPLOYEE	123	\N	0	\N
126	COMPANY	nv010.congty6@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Phạm Minh Nhân	0830005010	ACTIVE	EMPLOYEE	124	\N	0	\N
127	COMPANY	nv011.congty6@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Hoàng Ngọc Quyên	0830005011	ACTIVE	EMPLOYEE	125	\N	0	\N
128	COMPANY	nv012.congty6@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Phan Văn Kiên	0830005012	ACTIVE	EMPLOYEE	126	\N	0	\N
129	SUPPLIER	bep2.demo@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Ngô Văn Tài	0740000097	ACTIVE	\N	\N	2	0	\N
130	SUPPLIER	bep3.demo@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Lý Thị Mai	0740000194	ACTIVE	\N	\N	3	0	\N
131	SUPPLIER	bep4.demo@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Trương Minh Khoa	0740000291	ACTIVE	\N	\N	4	0	\N
132	SUPPLIER	bep5.demo@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Đinh Thu Trang	0740000388	ACTIVE	\N	\N	5	0	\N
133	SUPPLIER	bep6.demo@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Mai Quốc Việt	0740000485	ACTIVE	\N	\N	6	0	\N
134	SUPPLIER	bep7.demo@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Hồ Thanh Bình	0740000582	ACTIVE	\N	\N	7	0	\N
135	SUPPLIER	bep8.demo@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Tạ Ngọc Ánh	0740000679	ACTIVE	\N	\N	8	0	\N
136	SUPPLIER	bep9.demo@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Châu Gia Huy	0740000776	ACTIVE	\N	\N	9	0	\N
137	SUPPLIER	bep10.demo@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	La Thị Diễm	0740000873	ACTIVE	\N	\N	10	0	\N
138	SUPPLIER	bep11.demo@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Kiều Minh Tâm	0740000970	ACTIVE	\N	\N	11	0	\N
139	SUPPLIER	bep12.demo@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Lâm Bảo Ngọc	0740001067	ACTIVE	\N	\N	12	0	\N
140	SUPPLIER	bep13.demo@example.test	$2a$10$XXIVBHWeYMDK81ogrJf5M.F5rCtcVvH1Ae8UCRfHILagAFBC02MKa	Quách Văn Lợi	0740001164	ACTIVE	\N	\N	13	0	\N
1	PLATFORM_ADMIN	admin@ecatering.local	$2a$10$6rlQ34Pl.SNbN3p3fy5UvOkrwvtlJGdr.VadHiBLce5ty.HAXgZwu	Quản trị nền tảng	\N	ACTIVE	\N	\N	\N	0	\N
325	COMPANY	congty7.demo@example.test	$2a$10$6rlQ34Pl.SNbN3p3fy5UvOkrwvtlJGdr.VadHiBLce5ty.HAXgZwu	Lý Thanh Hải	0907000701	ACTIVE	COMPANY_ADMIN	311	\N	0	\N
326	COMPANY	nv001.congty7@example.test	$2a$10$6rlQ34Pl.SNbN3p3fy5UvOkrwvtlJGdr.VadHiBLce5ty.HAXgZwu	Bùi Minh Sơn	0900007001	ACTIVE	EMPLOYEE	312	\N	0	\N
327	COMPANY	nv002.congty7@example.test	$2a$10$6rlQ34Pl.SNbN3p3fy5UvOkrwvtlJGdr.VadHiBLce5ty.HAXgZwu	Đỗ Quốc Bình	0900007002	ACTIVE	EMPLOYEE	313	\N	0	\N
328	COMPANY	nv003.congty7@example.test	$2a$10$6rlQ34Pl.SNbN3p3fy5UvOkrwvtlJGdr.VadHiBLce5ty.HAXgZwu	Hồ Văn Khoa	0900007003	ACTIVE	EMPLOYEE	314	\N	0	\N
329	COMPANY	nv004.congty7@example.test	$2a$10$6rlQ34Pl.SNbN3p3fy5UvOkrwvtlJGdr.VadHiBLce5ty.HAXgZwu	Ngô Ngọc Quân	0900007004	ACTIVE	EMPLOYEE	315	\N	0	\N
330	COMPANY	nv005.congty7@example.test	$2a$10$6rlQ34Pl.SNbN3p3fy5UvOkrwvtlJGdr.VadHiBLce5ty.HAXgZwu	Nguyễn Thu An	0900007005	ACTIVE	EMPLOYEE	316	\N	0	\N
331	COMPANY	nv006.congty7@example.test	$2a$10$6rlQ34Pl.SNbN3p3fy5UvOkrwvtlJGdr.VadHiBLce5ty.HAXgZwu	Trần Thị Hạnh	0900007006	ACTIVE	EMPLOYEE	317	\N	0	\N
332	COMPANY	nv007.congty7@example.test	$2a$10$6rlQ34Pl.SNbN3p3fy5UvOkrwvtlJGdr.VadHiBLce5ty.HAXgZwu	Lê Thanh Phúc	0900007007	ACTIVE	EMPLOYEE	318	\N	0	\N
333	COMPANY	nv008.congty7@example.test	$2a$10$6rlQ34Pl.SNbN3p3fy5UvOkrwvtlJGdr.VadHiBLce5ty.HAXgZwu	Phạm Hữu Vy	0900007008	ACTIVE	EMPLOYEE	319	\N	0	\N
334	COMPANY	nv009.congty7@example.test	$2a$10$6rlQ34Pl.SNbN3p3fy5UvOkrwvtlJGdr.VadHiBLce5ty.HAXgZwu	Hoàng Minh Giang	0900007009	ACTIVE	EMPLOYEE	320	\N	0	\N
335	COMPANY	nv010.congty7@example.test	$2a$10$6rlQ34Pl.SNbN3p3fy5UvOkrwvtlJGdr.VadHiBLce5ty.HAXgZwu	Phan Quốc Oanh	0900007010	ACTIVE	EMPLOYEE	321	\N	0	\N
336	COMPANY	nv011.congty7@example.test	$2a$10$6rlQ34Pl.SNbN3p3fy5UvOkrwvtlJGdr.VadHiBLce5ty.HAXgZwu	Vũ Văn Uyên	0900007011	DISABLED	EMPLOYEE	322	\N	0	\N
337	COMPANY	nv012.congty7@example.test	\N	Đặng Ngọc Dũng	0900007012	PENDING_ACTIVATION	EMPLOYEE	323	\N	0	\N
338	COMPANY	congty8.demo@example.test	$2a$10$6rlQ34Pl.SNbN3p3fy5UvOkrwvtlJGdr.VadHiBLce5ty.HAXgZwu	Phạm Minh Quang	0907000802	ACTIVE	COMPANY_ADMIN	324	\N	0	\N
339	COMPANY	nv001.congty8@example.test	$2a$10$6rlQ34Pl.SNbN3p3fy5UvOkrwvtlJGdr.VadHiBLce5ty.HAXgZwu	Đỗ Ngọc Tâm	0900008001	ACTIVE	EMPLOYEE	325	\N	0	\N
340	COMPANY	nv002.congty8@example.test	$2a$10$6rlQ34Pl.SNbN3p3fy5UvOkrwvtlJGdr.VadHiBLce5ty.HAXgZwu	Hồ Thu Châu	0900008002	ACTIVE	EMPLOYEE	326	\N	0	\N
341	COMPANY	nv003.congty8@example.test	$2a$10$6rlQ34Pl.SNbN3p3fy5UvOkrwvtlJGdr.VadHiBLce5ty.HAXgZwu	Ngô Thị Linh	0900008003	ACTIVE	EMPLOYEE	327	\N	0	\N
342	COMPANY	nv004.congty8@example.test	$2a$10$6rlQ34Pl.SNbN3p3fy5UvOkrwvtlJGdr.VadHiBLce5ty.HAXgZwu	Nguyễn Thanh Sơn	0900008004	ACTIVE	EMPLOYEE	328	\N	0	\N
343	COMPANY	nv005.congty8@example.test	$2a$10$6rlQ34Pl.SNbN3p3fy5UvOkrwvtlJGdr.VadHiBLce5ty.HAXgZwu	Trần Hữu Bình	0900008005	ACTIVE	EMPLOYEE	329	\N	0	\N
344	COMPANY	nv006.congty8@example.test	$2a$10$6rlQ34Pl.SNbN3p3fy5UvOkrwvtlJGdr.VadHiBLce5ty.HAXgZwu	Lê Minh Khoa	0900008006	ACTIVE	EMPLOYEE	330	\N	0	\N
345	COMPANY	congty9.demo@example.test	$2a$10$6rlQ34Pl.SNbN3p3fy5UvOkrwvtlJGdr.VadHiBLce5ty.HAXgZwu	Trịnh Bảo Ngọc	0907000903	ACTIVE	COMPANY_ADMIN	331	\N	0	\N
346	COMPANY	nv001.congty9@example.test	$2a$10$6rlQ34Pl.SNbN3p3fy5UvOkrwvtlJGdr.VadHiBLce5ty.HAXgZwu	Hồ Thanh Uyên	0900009001	ACTIVE	EMPLOYEE	332	\N	0	\N
347	COMPANY	nv002.congty9@example.test	$2a$10$6rlQ34Pl.SNbN3p3fy5UvOkrwvtlJGdr.VadHiBLce5ty.HAXgZwu	Ngô Hữu Dũng	0900009002	ACTIVE	EMPLOYEE	333	\N	0	\N
348	COMPANY	nv003.congty9@example.test	$2a$10$6rlQ34Pl.SNbN3p3fy5UvOkrwvtlJGdr.VadHiBLce5ty.HAXgZwu	Nguyễn Minh Nam	0900009003	ACTIVE	EMPLOYEE	334	\N	0	\N
349	COMPANY	nv004.congty9@example.test	$2a$10$6rlQ34Pl.SNbN3p3fy5UvOkrwvtlJGdr.VadHiBLce5ty.HAXgZwu	Trần Quốc Tâm	0900009004	ACTIVE	EMPLOYEE	335	\N	0	\N
350	COMPANY	nv005.congty9@example.test	$2a$10$6rlQ34Pl.SNbN3p3fy5UvOkrwvtlJGdr.VadHiBLce5ty.HAXgZwu	Lê Văn Châu	0900009005	ACTIVE	EMPLOYEE	336	\N	0	\N
351	COMPANY	nv006.congty9@example.test	$2a$10$6rlQ34Pl.SNbN3p3fy5UvOkrwvtlJGdr.VadHiBLce5ty.HAXgZwu	Phạm Ngọc Linh	0900009006	ACTIVE	EMPLOYEE	337	\N	0	\N
352	COMPANY	congty10.demo@example.test	$2a$10$6rlQ34Pl.SNbN3p3fy5UvOkrwvtlJGdr.VadHiBLce5ty.HAXgZwu	Đoàn Văn Thành	0907001004	ACTIVE	COMPANY_ADMIN	338	\N	0	\N
353	COMPANY	nv001.congty10@example.test	$2a$10$6rlQ34Pl.SNbN3p3fy5UvOkrwvtlJGdr.VadHiBLce5ty.HAXgZwu	Ngô Quốc Vy	0900010001	ACTIVE	EMPLOYEE	339	\N	0	\N
354	COMPANY	nv002.congty10@example.test	$2a$10$6rlQ34Pl.SNbN3p3fy5UvOkrwvtlJGdr.VadHiBLce5ty.HAXgZwu	Nguyễn Văn Giang	0900010002	ACTIVE	EMPLOYEE	340	\N	0	\N
355	COMPANY	nv003.congty10@example.test	$2a$10$6rlQ34Pl.SNbN3p3fy5UvOkrwvtlJGdr.VadHiBLce5ty.HAXgZwu	Trần Ngọc Oanh	0900010003	ACTIVE	EMPLOYEE	341	\N	0	\N
356	COMPANY	nv004.congty10@example.test	$2a$10$6rlQ34Pl.SNbN3p3fy5UvOkrwvtlJGdr.VadHiBLce5ty.HAXgZwu	Lê Thu Uyên	0900010004	ACTIVE	EMPLOYEE	342	\N	0	\N
357	COMPANY	congty11.demo@example.test	$2a$10$6rlQ34Pl.SNbN3p3fy5UvOkrwvtlJGdr.VadHiBLce5ty.HAXgZwu	Mai Thị Phương	0907001105	ACTIVE	COMPANY_ADMIN	343	\N	0	\N
358	COMPANY	nv001.congty11@example.test	$2a$10$6rlQ34Pl.SNbN3p3fy5UvOkrwvtlJGdr.VadHiBLce5ty.HAXgZwu	Nguyễn Thu An	0900011001	ACTIVE	EMPLOYEE	344	\N	0	\N
359	COMPANY	nv002.congty11@example.test	$2a$10$6rlQ34Pl.SNbN3p3fy5UvOkrwvtlJGdr.VadHiBLce5ty.HAXgZwu	Trần Thị Hạnh	0900011002	ACTIVE	EMPLOYEE	345	\N	0	\N
360	COMPANY	nv003.congty11@example.test	$2a$10$6rlQ34Pl.SNbN3p3fy5UvOkrwvtlJGdr.VadHiBLce5ty.HAXgZwu	Lê Thanh Phúc	0900011003	ACTIVE	EMPLOYEE	346	\N	0	\N
361	COMPANY	nv004.congty11@example.test	$2a$10$6rlQ34Pl.SNbN3p3fy5UvOkrwvtlJGdr.VadHiBLce5ty.HAXgZwu	Phạm Hữu Vy	0900011004	ACTIVE	EMPLOYEE	347	\N	0	\N
362	COMPANY	nv005.congty11@example.test	$2a$10$6rlQ34Pl.SNbN3p3fy5UvOkrwvtlJGdr.VadHiBLce5ty.HAXgZwu	Hoàng Minh Giang	0900011005	ACTIVE	EMPLOYEE	348	\N	0	\N
363	COMPANY	nv006.congty11@example.test	$2a$10$6rlQ34Pl.SNbN3p3fy5UvOkrwvtlJGdr.VadHiBLce5ty.HAXgZwu	Phan Quốc Oanh	0900011006	ACTIVE	EMPLOYEE	349	\N	0	\N
364	COMPANY	congty12.demo@example.test	$2a$10$6rlQ34Pl.SNbN3p3fy5UvOkrwvtlJGdr.VadHiBLce5ty.HAXgZwu	Hồ Quang Việt	0907001206	ACTIVE	COMPANY_ADMIN	350	\N	0	\N
365	COMPANY	nv001.congty12@example.test	$2a$10$6rlQ34Pl.SNbN3p3fy5UvOkrwvtlJGdr.VadHiBLce5ty.HAXgZwu	Trần Hữu Bình	0900012001	ACTIVE	EMPLOYEE	351	\N	0	\N
366	COMPANY	nv002.congty12@example.test	$2a$10$6rlQ34Pl.SNbN3p3fy5UvOkrwvtlJGdr.VadHiBLce5ty.HAXgZwu	Lê Minh Khoa	0900012002	ACTIVE	EMPLOYEE	352	\N	0	\N
367	COMPANY	nv003.congty12@example.test	$2a$10$6rlQ34Pl.SNbN3p3fy5UvOkrwvtlJGdr.VadHiBLce5ty.HAXgZwu	Phạm Quốc Quân	0900012003	ACTIVE	EMPLOYEE	353	\N	0	\N
368	COMPANY	nv004.congty12@example.test	$2a$10$6rlQ34Pl.SNbN3p3fy5UvOkrwvtlJGdr.VadHiBLce5ty.HAXgZwu	Hoàng Văn An	0900012004	ACTIVE	EMPLOYEE	354	\N	0	\N
369	COMPANY	nv005.congty12@example.test	$2a$10$6rlQ34Pl.SNbN3p3fy5UvOkrwvtlJGdr.VadHiBLce5ty.HAXgZwu	Phan Ngọc Hạnh	0900012005	ACTIVE	EMPLOYEE	355	\N	0	\N
370	COMPANY	nv006.congty12@example.test	$2a$10$6rlQ34Pl.SNbN3p3fy5UvOkrwvtlJGdr.VadHiBLce5ty.HAXgZwu	Vũ Thu Phúc	0900012006	ACTIVE	EMPLOYEE	356	\N	0	\N
\.


--
-- Data for Name: account_token; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.account_token (id, token_hash, purpose, expires_at, used_at, user_account_id) FROM stdin;
\.


--
-- Data for Name: bank; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.bank (id, bin, short_name, name) FROM stdin;
1	970436	Vietcombank	Ngân hàng TMCP Ngoại thương Việt Nam
2	970415	VietinBank	Ngân hàng TMCP Công Thương Việt Nam
3	970418	BIDV	Ngân hàng TMCP Đầu tư và Phát triển Việt Nam
4	970405	Agribank	Ngân hàng Nông nghiệp và Phát triển Nông thôn Việt Nam
5	970407	Techcombank	Ngân hàng TMCP Kỹ Thương Việt Nam
6	970422	MB	Ngân hàng TMCP Quân đội
7	970416	ACB	Ngân hàng TMCP Á Châu
8	970432	VPBank	Ngân hàng TMCP Việt Nam Thịnh Vượng
9	970423	TPBank	Ngân hàng TMCP Tiên Phong
10	970403	Sacombank	Ngân hàng TMCP Sài Gòn Thương Tín
11	970437	HDBank	Ngân hàng TMCP Phát triển Thành phố Hồ Chí Minh
12	970441	VIB	Ngân hàng TMCP Quốc tế Việt Nam
13	970443	SHB	Ngân hàng TMCP Sài Gòn - Hà Nội
14	970431	Eximbank	Ngân hàng TMCP Xuất Nhập khẩu Việt Nam
15	970426	MSB	Ngân hàng TMCP Hàng Hải Việt Nam
16	970448	OCB	Ngân hàng TMCP Phương Đông
17	970440	SeABank	Ngân hàng TMCP Đông Nam Á
18	970449	LPBank	Ngân hàng TMCP Lộc Phát Việt Nam
19	970428	Nam A Bank	Ngân hàng TMCP Nam Á
20	970409	BacABank	Ngân hàng TMCP Bắc Á
21	970425	ABBANK	Ngân hàng TMCP An Bình
22	970427	VietABank	Ngân hàng TMCP Việt Á
23	970412	PVcomBank	Ngân hàng TMCP Đại Chúng Việt Nam
24	970452	KienlongBank	Ngân hàng TMCP Kiên Long
25	970438	BaoViet Bank	Ngân hàng TMCP Bảo Việt
26	970400	Saigonbank	Ngân hàng TMCP Sài Gòn Công Thương
27	970429	SCB	Ngân hàng TMCP Sài Gòn
28	970419	NCB	Ngân hàng TMCP Quốc Dân
29	970454	BVBank	Ngân hàng TMCP Bản Việt
30	970430	PGBank	Ngân hàng TMCP Thịnh vượng và Phát triển
31	970433	VietBank	Ngân hàng TMCP Việt Nam Thương Tín
\.


--
-- Data for Name: company_lock_log; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.company_lock_log (id, new_status, occurred_at, reason, company_id, user_account_id) FROM stdin;
1	DISABLED	2026-11-20 10:00:00+07	Thông tin đăng ký không khớp giấy phép kinh doanh.	6	1
\.


--
-- Data for Name: contract_template; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.contract_template (id, name, part_b_text) FROM stdin;
1	Hợp đồng cung cấp suất ăn công nghiệp (mẫu chuẩn)	Điều 1. Đối tượng hợp đồng. Bên B cung cấp suất ăn công nghiệp cho người lao động của Bên A theo phạm vi phục vụ, ngày phục vụ, địa chỉ giao hàng và thời hạn ghi tại Phần A. Số suất của từng ngày, từng ca là số lượng được chốt trên hệ thống khi ca đóng đặt món. Số suất dự kiến tại Phần A chỉ có giá trị tham khảo.\r\n\r\nĐiều 2. Thực đơn và đặt suất ăn. Bên B công bố thực đơn tuần trên hệ thống trước thời điểm mở đặt món của ca đầu tiên trong tuần. Người lao động của Bên A tự đặt suất ăn trên hệ thống trong thời gian mở đặt món của từng ca. Khi ca đóng đặt món, số lượng được chốt và là căn cứ để giao hàng và thanh toán.\r\n\r\nĐiều 3. Đơn giá và cơ cấu suất ăn. Đơn giá và cơ cấu suất ăn áp dụng theo bảng giá đã được hai bên xác nhận trên hệ thống tại ngày phục vụ. Mọi thay đổi về đơn giá hoặc cơ cấu suất ăn chỉ có hiệu lực khi Bên A xác nhận trên hệ thống và không áp dụng cho những ngày đã chốt số lượng. Đơn giá đã bao gồm chi phí vận chuyển đến địa chỉ giao hàng.\r\n\r\nĐiều 4. Giao nhận. Bên B giao suất ăn tại địa chỉ giao hàng ghi tại Phần A, đúng giờ giao của từng ca. Người nhận hàng của Bên A kiểm đếm và ghi nhận số suất thực nhận trên hệ thống. Suất ăn thiếu, hư hỏng hoặc không đạt chất lượng được hai bên ghi nhận ngay khi nhận và không tính tiền.\r\n\r\nĐiều 5. Chất lượng và an toàn thực phẩm. Bên B bảo đảm nguyên liệu có nguồn gốc rõ ràng, chế biến và vận chuyển theo quy định về an toàn thực phẩm, duy trì giấy chứng nhận cơ sở đủ điều kiện an toàn thực phẩm còn hiệu lực và lưu mẫu thức ăn theo quy định. Bên B chịu trách nhiệm trước pháp luật và bồi thường thiệt hại phát sinh do suất ăn không bảo đảm an toàn thực phẩm.\r\n\r\nĐiều 6. Thanh toán. Bên A thanh toán theo chu kỳ và hạn thanh toán ghi tại Phần A, căn cứ bảng kê lập trên hệ thống từ số suất thực nhận. Thuế giá trị gia tăng và các khoản phụ phí, nếu có, theo ghi chú của bảng giá đã xác nhận. Phương thức thanh toán do Bên B thông báo trên hệ thống.\r\n\r\nĐiều 7. Quyền và nghĩa vụ của Bên A. Bên A cung cấp đầy đủ, chính xác thông tin người lao động và địa điểm nhận hàng; bố trí người nhận hàng theo giờ giao; thanh toán đúng hạn; phản hồi kịp thời về chất lượng suất ăn.\r\n\r\nĐiều 8. Quyền và nghĩa vụ của Bên B. Bên B cung cấp suất ăn đúng thực đơn, cơ cấu, số lượng và thời gian đã chốt; thông báo sớm cho Bên A khi không thể giao đúng hẹn; được thanh toán đầy đủ, đúng hạn theo bảng kê đã đối soát.\r\n\r\nĐiều 9. Chấm dứt hợp đồng. Hợp đồng chấm dứt khi hết thời hạn ghi tại Phần A. Mỗi bên được chấm dứt hợp đồng trước thời hạn khi báo trước cho bên kia theo số ngày báo trước ghi tại Phần A. Các suất ăn đã chốt số lượng trước ngày chấm dứt vẫn được giao và thanh toán theo hợp đồng.\r\n\r\nĐiều 10. Giải quyết tranh chấp. Tranh chấp phát sinh được hai bên thương lượng trên tinh thần hợp tác. Trường hợp không thương lượng được, một trong hai bên có quyền đưa tranh chấp ra Tòa án nhân dân có thẩm quyền để giải quyết.\r\n\r\nĐiều 11. Điều khoản chung. Hợp đồng có hiệu lực từ ngày bắt đầu ghi tại Phần A, sau khi Bên A xác nhận trên hệ thống. Hợp đồng được lập thành hai bản giấy có giá trị pháp lý như nhau, mỗi bên giữ một bản. Các vấn đề chưa quy định trong hợp đồng thực hiện theo quy định của pháp luật hiện hành.
\.


--
-- Data for Name: kitchen; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.kitchen (id, code, name, supplier_id, address_id) FROM stdin;
1	B01	Bếp chính	1	2
2	B01	Bếp chính	2	9
3	B01	Bếp chính	3	10
4	B01	Bếp chính	4	11
5	B01	Bếp chính	5	12
6	B01	Bếp chính	6	13
7	B01	Bếp chính	7	14
8	B01	Bếp chính	8	15
9	B01	Bếp chính	9	16
10	B01	Bếp chính	10	17
11	B01	Bếp chính	11	18
12	B01	Bếp chính	12	19
13	B01	Bếp chính	13	20
14	B01	Bếp chính	14	67
\.


--
-- Data for Name: partnership; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.partnership (id, started_at, status, company_id, supplier_id) FROM stdin;
1	2026-10-26 09:00:00+07	ACTIVE	1	1
2	2026-11-19 10:00:00+07	ACTIVE	2	1
15	2026-05-11 11:00:00+07	ACTIVE	31	1
16	2026-11-06 11:00:00+07	ACTIVE	32	1
17	2026-11-11 11:00:00+07	ACTIVE	33	1
18	2026-11-21 11:00:00+07	ACTIVE	34	1
19	2026-07-02 11:00:00+07	ACTIVE	35	1
20	2026-03-03 11:00:00+07	ACTIVE	36	1
21	2026-02-11 11:00:00+07	ENDED	5	4
\.


--
-- Data for Name: contract; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.contract (id, contract_no, start_date, end_date, billing_cycle, payment_due_days, representative_a, representative_b, notice_days, part_b_text, status, partnership_id, contract_template_id, kitchen_id, version, representative_a_title, representative_b_title, serving_target, sent_at, sent_pdf_key, confirmed_at, confirmed_by_id, scan_file_key, scan_file_name, reject_reason, cancel_reason, created_at, termination_date, expiry_reminded_at) FROM stdin;
1	HĐ-2026-0001	2026-11-02	2027-04-30	WEEK	7	Nguyễn Minh	Trần Hoa	30	Điều 1. Đối tượng hợp đồng. Bên B cung cấp suất ăn công nghiệp cho người lao động của Bên A theo phạm vi phục vụ, ngày phục vụ, địa chỉ giao hàng và thời hạn ghi tại Phần A. Số suất của từng ngày, từng ca là số lượng được chốt trên hệ thống khi ca đóng đặt món. Số suất dự kiến tại Phần A chỉ có giá trị tham khảo.\r\n\r\nĐiều 2. Thực đơn và đặt suất ăn. Bên B công bố thực đơn tuần trên hệ thống trước thời điểm mở đặt món của ca đầu tiên trong tuần. Người lao động của Bên A tự đặt suất ăn trên hệ thống trong thời gian mở đặt món của từng ca. Khi ca đóng đặt món, số lượng được chốt và là căn cứ để giao hàng và thanh toán.\r\n\r\nĐiều 3. Đơn giá và cơ cấu suất ăn. Đơn giá và cơ cấu suất ăn áp dụng theo bảng giá đã được hai bên xác nhận trên hệ thống tại ngày phục vụ. Mọi thay đổi về đơn giá hoặc cơ cấu suất ăn chỉ có hiệu lực khi Bên A xác nhận trên hệ thống và không áp dụng cho những ngày đã chốt số lượng. Đơn giá đã bao gồm chi phí vận chuyển đến địa chỉ giao hàng.\r\n\r\nĐiều 4. Giao nhận. Bên B giao suất ăn tại địa chỉ giao hàng ghi tại Phần A, đúng giờ giao của từng ca. Người nhận hàng của Bên A kiểm đếm và ghi nhận số suất thực nhận trên hệ thống. Suất ăn thiếu, hư hỏng hoặc không đạt chất lượng được hai bên ghi nhận ngay khi nhận và không tính tiền.\r\n\r\nĐiều 5. Chất lượng và an toàn thực phẩm. Bên B bảo đảm nguyên liệu có nguồn gốc rõ ràng, chế biến và vận chuyển theo quy định về an toàn thực phẩm, duy trì giấy chứng nhận cơ sở đủ điều kiện an toàn thực phẩm còn hiệu lực và lưu mẫu thức ăn theo quy định. Bên B chịu trách nhiệm trước pháp luật và bồi thường thiệt hại phát sinh do suất ăn không bảo đảm an toàn thực phẩm.\r\n\r\nĐiều 6. Thanh toán. Bên A thanh toán theo chu kỳ và hạn thanh toán ghi tại Phần A, căn cứ bảng kê lập trên hệ thống từ số suất thực nhận. Thuế giá trị gia tăng và các khoản phụ phí, nếu có, theo ghi chú của bảng giá đã xác nhận. Phương thức thanh toán do Bên B thông báo trên hệ thống.\r\n\r\nĐiều 7. Quyền và nghĩa vụ của Bên A. Bên A cung cấp đầy đủ, chính xác thông tin người lao động và địa điểm nhận hàng; bố trí người nhận hàng theo giờ giao; thanh toán đúng hạn; phản hồi kịp thời về chất lượng suất ăn.\r\n\r\nĐiều 8. Quyền và nghĩa vụ của Bên B. Bên B cung cấp suất ăn đúng thực đơn, cơ cấu, số lượng và thời gian đã chốt; thông báo sớm cho Bên A khi không thể giao đúng hẹn; được thanh toán đầy đủ, đúng hạn theo bảng kê đã đối soát.\r\n\r\nĐiều 9. Chấm dứt hợp đồng. Hợp đồng chấm dứt khi hết thời hạn ghi tại Phần A. Mỗi bên được chấm dứt hợp đồng trước thời hạn khi báo trước cho bên kia theo số ngày báo trước ghi tại Phần A. Các suất ăn đã chốt số lượng trước ngày chấm dứt vẫn được giao và thanh toán theo hợp đồng.\r\n\r\nĐiều 10. Giải quyết tranh chấp. Tranh chấp phát sinh được hai bên thương lượng trên tinh thần hợp tác. Trường hợp không thương lượng được, một trong hai bên có quyền đưa tranh chấp ra Tòa án nhân dân có thẩm quyền để giải quyết.\r\n\r\nĐiều 11. Điều khoản chung. Hợp đồng có hiệu lực từ ngày bắt đầu ghi tại Phần A, sau khi Bên A xác nhận trên hệ thống. Hợp đồng được lập thành hai bản giấy có giá trị pháp lý như nhau, mỗi bên giữ một bản. Các vấn đề chưa quy định trong hợp đồng thực hiện theo quy định của pháp luật hiện hành.	ACTIVE	1	1	1	0	Giám đốc	Giám đốc	Cán bộ công nhân viên Công ty An Phát	2026-10-29 10:00:00+07	\N	2026-10-30 15:00:00+07	2	\N	\N	\N	\N	2026-10-29 09:00:00+07	\N	\N
12	HĐ-2026-0002	2026-06-01	2026-08-31	MONTH	10	Lý Thanh Hải	Trần Hoa	30	Điều 1. Đối tượng hợp đồng. Bên B cung cấp suất ăn công nghiệp cho người lao động của Bên A theo phạm vi phục vụ, ngày phục vụ, địa chỉ giao hàng và thời hạn ghi tại Phần A. Số suất của từng ngày, từng ca là số lượng được chốt trên hệ thống khi ca đóng đặt món. Số suất dự kiến tại Phần A chỉ có giá trị tham khảo.\r\n\r\nĐiều 2. Thực đơn và đặt suất ăn. Bên B công bố thực đơn tuần trên hệ thống trước thời điểm mở đặt món của ca đầu tiên trong tuần. Người lao động của Bên A tự đặt suất ăn trên hệ thống trong thời gian mở đặt món của từng ca. Khi ca đóng đặt món, số lượng được chốt và là căn cứ để giao hàng và thanh toán.\r\n\r\nĐiều 3. Đơn giá và cơ cấu suất ăn. Đơn giá và cơ cấu suất ăn áp dụng theo bảng giá đã được hai bên xác nhận trên hệ thống tại ngày phục vụ. Mọi thay đổi về đơn giá hoặc cơ cấu suất ăn chỉ có hiệu lực khi Bên A xác nhận trên hệ thống và không áp dụng cho những ngày đã chốt số lượng. Đơn giá đã bao gồm chi phí vận chuyển đến địa chỉ giao hàng.\r\n\r\nĐiều 4. Giao nhận. Bên B giao suất ăn tại địa chỉ giao hàng ghi tại Phần A, đúng giờ giao của từng ca. Người nhận hàng của Bên A kiểm đếm và ghi nhận số suất thực nhận trên hệ thống. Suất ăn thiếu, hư hỏng hoặc không đạt chất lượng được hai bên ghi nhận ngay khi nhận và không tính tiền.\r\n\r\nĐiều 5. Chất lượng và an toàn thực phẩm. Bên B bảo đảm nguyên liệu có nguồn gốc rõ ràng, chế biến và vận chuyển theo quy định về an toàn thực phẩm, duy trì giấy chứng nhận cơ sở đủ điều kiện an toàn thực phẩm còn hiệu lực và lưu mẫu thức ăn theo quy định. Bên B chịu trách nhiệm trước pháp luật và bồi thường thiệt hại phát sinh do suất ăn không bảo đảm an toàn thực phẩm.\r\n\r\nĐiều 6. Thanh toán. Bên A thanh toán theo chu kỳ và hạn thanh toán ghi tại Phần A, căn cứ bảng kê lập trên hệ thống từ số suất thực nhận. Thuế giá trị gia tăng và các khoản phụ phí, nếu có, theo ghi chú của bảng giá đã xác nhận. Phương thức thanh toán do Bên B thông báo trên hệ thống.\r\n\r\nĐiều 7. Quyền và nghĩa vụ của Bên A. Bên A cung cấp đầy đủ, chính xác thông tin người lao động và địa điểm nhận hàng; bố trí người nhận hàng theo giờ giao; thanh toán đúng hạn; phản hồi kịp thời về chất lượng suất ăn.\r\n\r\nĐiều 8. Quyền và nghĩa vụ của Bên B. Bên B cung cấp suất ăn đúng thực đơn, cơ cấu, số lượng và thời gian đã chốt; thông báo sớm cho Bên A khi không thể giao đúng hẹn; được thanh toán đầy đủ, đúng hạn theo bảng kê đã đối soát.\r\n\r\nĐiều 9. Chấm dứt hợp đồng. Hợp đồng chấm dứt khi hết thời hạn ghi tại Phần A. Mỗi bên được chấm dứt hợp đồng trước thời hạn khi báo trước cho bên kia theo số ngày báo trước ghi tại Phần A. Các suất ăn đã chốt số lượng trước ngày chấm dứt vẫn được giao và thanh toán theo hợp đồng.\r\n\r\nĐiều 10. Giải quyết tranh chấp. Tranh chấp phát sinh được hai bên thương lượng trên tinh thần hợp tác. Trường hợp không thương lượng được, một trong hai bên có quyền đưa tranh chấp ra Tòa án nhân dân có thẩm quyền để giải quyết.\r\n\r\nĐiều 11. Điều khoản chung. Hợp đồng có hiệu lực từ ngày bắt đầu ghi tại Phần A, sau khi Bên A xác nhận trên hệ thống. Hợp đồng được lập thành hai bản giấy có giá trị pháp lý như nhau, mỗi bên giữ một bản. Các vấn đề chưa quy định trong hợp đồng thực hiện theo quy định của pháp luật hiện hành.	EXPIRED	15	1	1	0	Giám đốc	Giám đốc	Cán bộ công nhân viên Công ty CP Dệt may Hòa Bình	2026-05-19 10:00:00+07	\N	2026-05-21 15:00:00+07	325	\N	\N	\N	\N	2026-05-19 08:00:00+07	\N	\N
13	HĐ-2026-0003	2026-09-01	2027-08-31	WEEK	7	Lý Thanh Hải	Trần Hoa	30	Điều 1. Đối tượng hợp đồng. Bên B cung cấp suất ăn công nghiệp cho người lao động của Bên A theo phạm vi phục vụ, ngày phục vụ, địa chỉ giao hàng và thời hạn ghi tại Phần A. Số suất của từng ngày, từng ca là số lượng được chốt trên hệ thống khi ca đóng đặt món. Số suất dự kiến tại Phần A chỉ có giá trị tham khảo.\r\n\r\nĐiều 2. Thực đơn và đặt suất ăn. Bên B công bố thực đơn tuần trên hệ thống trước thời điểm mở đặt món của ca đầu tiên trong tuần. Người lao động của Bên A tự đặt suất ăn trên hệ thống trong thời gian mở đặt món của từng ca. Khi ca đóng đặt món, số lượng được chốt và là căn cứ để giao hàng và thanh toán.\r\n\r\nĐiều 3. Đơn giá và cơ cấu suất ăn. Đơn giá và cơ cấu suất ăn áp dụng theo bảng giá đã được hai bên xác nhận trên hệ thống tại ngày phục vụ. Mọi thay đổi về đơn giá hoặc cơ cấu suất ăn chỉ có hiệu lực khi Bên A xác nhận trên hệ thống và không áp dụng cho những ngày đã chốt số lượng. Đơn giá đã bao gồm chi phí vận chuyển đến địa chỉ giao hàng.\r\n\r\nĐiều 4. Giao nhận. Bên B giao suất ăn tại địa chỉ giao hàng ghi tại Phần A, đúng giờ giao của từng ca. Người nhận hàng của Bên A kiểm đếm và ghi nhận số suất thực nhận trên hệ thống. Suất ăn thiếu, hư hỏng hoặc không đạt chất lượng được hai bên ghi nhận ngay khi nhận và không tính tiền.\r\n\r\nĐiều 5. Chất lượng và an toàn thực phẩm. Bên B bảo đảm nguyên liệu có nguồn gốc rõ ràng, chế biến và vận chuyển theo quy định về an toàn thực phẩm, duy trì giấy chứng nhận cơ sở đủ điều kiện an toàn thực phẩm còn hiệu lực và lưu mẫu thức ăn theo quy định. Bên B chịu trách nhiệm trước pháp luật và bồi thường thiệt hại phát sinh do suất ăn không bảo đảm an toàn thực phẩm.\r\n\r\nĐiều 6. Thanh toán. Bên A thanh toán theo chu kỳ và hạn thanh toán ghi tại Phần A, căn cứ bảng kê lập trên hệ thống từ số suất thực nhận. Thuế giá trị gia tăng và các khoản phụ phí, nếu có, theo ghi chú của bảng giá đã xác nhận. Phương thức thanh toán do Bên B thông báo trên hệ thống.\r\n\r\nĐiều 7. Quyền và nghĩa vụ của Bên A. Bên A cung cấp đầy đủ, chính xác thông tin người lao động và địa điểm nhận hàng; bố trí người nhận hàng theo giờ giao; thanh toán đúng hạn; phản hồi kịp thời về chất lượng suất ăn.\r\n\r\nĐiều 8. Quyền và nghĩa vụ của Bên B. Bên B cung cấp suất ăn đúng thực đơn, cơ cấu, số lượng và thời gian đã chốt; thông báo sớm cho Bên A khi không thể giao đúng hẹn; được thanh toán đầy đủ, đúng hạn theo bảng kê đã đối soát.\r\n\r\nĐiều 9. Chấm dứt hợp đồng. Hợp đồng chấm dứt khi hết thời hạn ghi tại Phần A. Mỗi bên được chấm dứt hợp đồng trước thời hạn khi báo trước cho bên kia theo số ngày báo trước ghi tại Phần A. Các suất ăn đã chốt số lượng trước ngày chấm dứt vẫn được giao và thanh toán theo hợp đồng.\r\n\r\nĐiều 10. Giải quyết tranh chấp. Tranh chấp phát sinh được hai bên thương lượng trên tinh thần hợp tác. Trường hợp không thương lượng được, một trong hai bên có quyền đưa tranh chấp ra Tòa án nhân dân có thẩm quyền để giải quyết.\r\n\r\nĐiều 11. Điều khoản chung. Hợp đồng có hiệu lực từ ngày bắt đầu ghi tại Phần A, sau khi Bên A xác nhận trên hệ thống. Hợp đồng được lập thành hai bản giấy có giá trị pháp lý như nhau, mỗi bên giữ một bản. Các vấn đề chưa quy định trong hợp đồng thực hiện theo quy định của pháp luật hiện hành.	TERMINATING	15	1	1	0	Giám đốc	Giám đốc	Cán bộ công nhân viên Công ty CP Dệt may Hòa Bình	2026-08-20 10:00:00+07	\N	2026-08-24 15:00:00+07	325	\N	\N	\N	\N	2026-08-20 08:00:00+07	2026-12-31	\N
14	HĐ-2026-0004	2026-12-14	2027-12-13	MONTH	15	Phạm Minh Quang	Trần Hoa	30	Điều 1. Đối tượng hợp đồng. Bên B cung cấp suất ăn công nghiệp cho người lao động của Bên A theo phạm vi phục vụ, ngày phục vụ, địa chỉ giao hàng và thời hạn ghi tại Phần A. Số suất của từng ngày, từng ca là số lượng được chốt trên hệ thống khi ca đóng đặt món. Số suất dự kiến tại Phần A chỉ có giá trị tham khảo.\r\n\r\nĐiều 2. Thực đơn và đặt suất ăn. Bên B công bố thực đơn tuần trên hệ thống trước thời điểm mở đặt món của ca đầu tiên trong tuần. Người lao động của Bên A tự đặt suất ăn trên hệ thống trong thời gian mở đặt món của từng ca. Khi ca đóng đặt món, số lượng được chốt và là căn cứ để giao hàng và thanh toán.\r\n\r\nĐiều 3. Đơn giá và cơ cấu suất ăn. Đơn giá và cơ cấu suất ăn áp dụng theo bảng giá đã được hai bên xác nhận trên hệ thống tại ngày phục vụ. Mọi thay đổi về đơn giá hoặc cơ cấu suất ăn chỉ có hiệu lực khi Bên A xác nhận trên hệ thống và không áp dụng cho những ngày đã chốt số lượng. Đơn giá đã bao gồm chi phí vận chuyển đến địa chỉ giao hàng.\r\n\r\nĐiều 4. Giao nhận. Bên B giao suất ăn tại địa chỉ giao hàng ghi tại Phần A, đúng giờ giao của từng ca. Người nhận hàng của Bên A kiểm đếm và ghi nhận số suất thực nhận trên hệ thống. Suất ăn thiếu, hư hỏng hoặc không đạt chất lượng được hai bên ghi nhận ngay khi nhận và không tính tiền.\r\n\r\nĐiều 5. Chất lượng và an toàn thực phẩm. Bên B bảo đảm nguyên liệu có nguồn gốc rõ ràng, chế biến và vận chuyển theo quy định về an toàn thực phẩm, duy trì giấy chứng nhận cơ sở đủ điều kiện an toàn thực phẩm còn hiệu lực và lưu mẫu thức ăn theo quy định. Bên B chịu trách nhiệm trước pháp luật và bồi thường thiệt hại phát sinh do suất ăn không bảo đảm an toàn thực phẩm.\r\n\r\nĐiều 6. Thanh toán. Bên A thanh toán theo chu kỳ và hạn thanh toán ghi tại Phần A, căn cứ bảng kê lập trên hệ thống từ số suất thực nhận. Thuế giá trị gia tăng và các khoản phụ phí, nếu có, theo ghi chú của bảng giá đã xác nhận. Phương thức thanh toán do Bên B thông báo trên hệ thống.\r\n\r\nĐiều 7. Quyền và nghĩa vụ của Bên A. Bên A cung cấp đầy đủ, chính xác thông tin người lao động và địa điểm nhận hàng; bố trí người nhận hàng theo giờ giao; thanh toán đúng hạn; phản hồi kịp thời về chất lượng suất ăn.\r\n\r\nĐiều 8. Quyền và nghĩa vụ của Bên B. Bên B cung cấp suất ăn đúng thực đơn, cơ cấu, số lượng và thời gian đã chốt; thông báo sớm cho Bên A khi không thể giao đúng hẹn; được thanh toán đầy đủ, đúng hạn theo bảng kê đã đối soát.\r\n\r\nĐiều 9. Chấm dứt hợp đồng. Hợp đồng chấm dứt khi hết thời hạn ghi tại Phần A. Mỗi bên được chấm dứt hợp đồng trước thời hạn khi báo trước cho bên kia theo số ngày báo trước ghi tại Phần A. Các suất ăn đã chốt số lượng trước ngày chấm dứt vẫn được giao và thanh toán theo hợp đồng.\r\n\r\nĐiều 10. Giải quyết tranh chấp. Tranh chấp phát sinh được hai bên thương lượng trên tinh thần hợp tác. Trường hợp không thương lượng được, một trong hai bên có quyền đưa tranh chấp ra Tòa án nhân dân có thẩm quyền để giải quyết.\r\n\r\nĐiều 11. Điều khoản chung. Hợp đồng có hiệu lực từ ngày bắt đầu ghi tại Phần A, sau khi Bên A xác nhận trên hệ thống. Hợp đồng được lập thành hai bản giấy có giá trị pháp lý như nhau, mỗi bên giữ một bản. Các vấn đề chưa quy định trong hợp đồng thực hiện theo quy định của pháp luật hiện hành.	CONFIRMED	16	1	1	0	Giám đốc	Giám đốc	Cán bộ công nhân viên Công ty TNHH Điện tử Minh Quang	2026-11-14 10:00:00+07	\N	2026-11-18 15:00:00+07	338	\N	\N	\N	\N	2026-11-14 08:00:00+07	\N	\N
15	HĐ-2026-0005	2026-12-07	2027-06-06	DAY	3	Trịnh Bảo Ngọc	Trần Hoa	30	Điều 1. Đối tượng hợp đồng. Bên B cung cấp suất ăn công nghiệp cho người lao động của Bên A theo phạm vi phục vụ, ngày phục vụ, địa chỉ giao hàng và thời hạn ghi tại Phần A. Số suất của từng ngày, từng ca là số lượng được chốt trên hệ thống khi ca đóng đặt món. Số suất dự kiến tại Phần A chỉ có giá trị tham khảo.\r\n\r\nĐiều 2. Thực đơn và đặt suất ăn. Bên B công bố thực đơn tuần trên hệ thống trước thời điểm mở đặt món của ca đầu tiên trong tuần. Người lao động của Bên A tự đặt suất ăn trên hệ thống trong thời gian mở đặt món của từng ca. Khi ca đóng đặt món, số lượng được chốt và là căn cứ để giao hàng và thanh toán.\r\n\r\nĐiều 3. Đơn giá và cơ cấu suất ăn. Đơn giá và cơ cấu suất ăn áp dụng theo bảng giá đã được hai bên xác nhận trên hệ thống tại ngày phục vụ. Mọi thay đổi về đơn giá hoặc cơ cấu suất ăn chỉ có hiệu lực khi Bên A xác nhận trên hệ thống và không áp dụng cho những ngày đã chốt số lượng. Đơn giá đã bao gồm chi phí vận chuyển đến địa chỉ giao hàng.\r\n\r\nĐiều 4. Giao nhận. Bên B giao suất ăn tại địa chỉ giao hàng ghi tại Phần A, đúng giờ giao của từng ca. Người nhận hàng của Bên A kiểm đếm và ghi nhận số suất thực nhận trên hệ thống. Suất ăn thiếu, hư hỏng hoặc không đạt chất lượng được hai bên ghi nhận ngay khi nhận và không tính tiền.\r\n\r\nĐiều 5. Chất lượng và an toàn thực phẩm. Bên B bảo đảm nguyên liệu có nguồn gốc rõ ràng, chế biến và vận chuyển theo quy định về an toàn thực phẩm, duy trì giấy chứng nhận cơ sở đủ điều kiện an toàn thực phẩm còn hiệu lực và lưu mẫu thức ăn theo quy định. Bên B chịu trách nhiệm trước pháp luật và bồi thường thiệt hại phát sinh do suất ăn không bảo đảm an toàn thực phẩm.\r\n\r\nĐiều 6. Thanh toán. Bên A thanh toán theo chu kỳ và hạn thanh toán ghi tại Phần A, căn cứ bảng kê lập trên hệ thống từ số suất thực nhận. Thuế giá trị gia tăng và các khoản phụ phí, nếu có, theo ghi chú của bảng giá đã xác nhận. Phương thức thanh toán do Bên B thông báo trên hệ thống.\r\n\r\nĐiều 7. Quyền và nghĩa vụ của Bên A. Bên A cung cấp đầy đủ, chính xác thông tin người lao động và địa điểm nhận hàng; bố trí người nhận hàng theo giờ giao; thanh toán đúng hạn; phản hồi kịp thời về chất lượng suất ăn.\r\n\r\nĐiều 8. Quyền và nghĩa vụ của Bên B. Bên B cung cấp suất ăn đúng thực đơn, cơ cấu, số lượng và thời gian đã chốt; thông báo sớm cho Bên A khi không thể giao đúng hẹn; được thanh toán đầy đủ, đúng hạn theo bảng kê đã đối soát.\r\n\r\nĐiều 9. Chấm dứt hợp đồng. Hợp đồng chấm dứt khi hết thời hạn ghi tại Phần A. Mỗi bên được chấm dứt hợp đồng trước thời hạn khi báo trước cho bên kia theo số ngày báo trước ghi tại Phần A. Các suất ăn đã chốt số lượng trước ngày chấm dứt vẫn được giao và thanh toán theo hợp đồng.\r\n\r\nĐiều 10. Giải quyết tranh chấp. Tranh chấp phát sinh được hai bên thương lượng trên tinh thần hợp tác. Trường hợp không thương lượng được, một trong hai bên có quyền đưa tranh chấp ra Tòa án nhân dân có thẩm quyền để giải quyết.\r\n\r\nĐiều 11. Điều khoản chung. Hợp đồng có hiệu lực từ ngày bắt đầu ghi tại Phần A, sau khi Bên A xác nhận trên hệ thống. Hợp đồng được lập thành hai bản giấy có giá trị pháp lý như nhau, mỗi bên giữ một bản. Các vấn đề chưa quy định trong hợp đồng thực hiện theo quy định của pháp luật hiện hành.	SENT	17	1	1	0	Giám đốc	Giám đốc	Cán bộ công nhân viên Công ty CP Logistics Đại Dương	2026-11-27 10:00:00+07	\N	\N	\N	\N	\N	\N	\N	2026-11-27 08:00:00+07	\N	\N
16	HĐ-2026-0006	2026-08-03	2027-02-02	MONTH	10	Mai Thị Phương	Trần Hoa	30	Điều 1. Đối tượng hợp đồng. Bên B cung cấp suất ăn công nghiệp cho người lao động của Bên A theo phạm vi phục vụ, ngày phục vụ, địa chỉ giao hàng và thời hạn ghi tại Phần A. Số suất của từng ngày, từng ca là số lượng được chốt trên hệ thống khi ca đóng đặt món. Số suất dự kiến tại Phần A chỉ có giá trị tham khảo.\r\n\r\nĐiều 2. Thực đơn và đặt suất ăn. Bên B công bố thực đơn tuần trên hệ thống trước thời điểm mở đặt món của ca đầu tiên trong tuần. Người lao động của Bên A tự đặt suất ăn trên hệ thống trong thời gian mở đặt món của từng ca. Khi ca đóng đặt món, số lượng được chốt và là căn cứ để giao hàng và thanh toán.\r\n\r\nĐiều 3. Đơn giá và cơ cấu suất ăn. Đơn giá và cơ cấu suất ăn áp dụng theo bảng giá đã được hai bên xác nhận trên hệ thống tại ngày phục vụ. Mọi thay đổi về đơn giá hoặc cơ cấu suất ăn chỉ có hiệu lực khi Bên A xác nhận trên hệ thống và không áp dụng cho những ngày đã chốt số lượng. Đơn giá đã bao gồm chi phí vận chuyển đến địa chỉ giao hàng.\r\n\r\nĐiều 4. Giao nhận. Bên B giao suất ăn tại địa chỉ giao hàng ghi tại Phần A, đúng giờ giao của từng ca. Người nhận hàng của Bên A kiểm đếm và ghi nhận số suất thực nhận trên hệ thống. Suất ăn thiếu, hư hỏng hoặc không đạt chất lượng được hai bên ghi nhận ngay khi nhận và không tính tiền.\r\n\r\nĐiều 5. Chất lượng và an toàn thực phẩm. Bên B bảo đảm nguyên liệu có nguồn gốc rõ ràng, chế biến và vận chuyển theo quy định về an toàn thực phẩm, duy trì giấy chứng nhận cơ sở đủ điều kiện an toàn thực phẩm còn hiệu lực và lưu mẫu thức ăn theo quy định. Bên B chịu trách nhiệm trước pháp luật và bồi thường thiệt hại phát sinh do suất ăn không bảo đảm an toàn thực phẩm.\r\n\r\nĐiều 6. Thanh toán. Bên A thanh toán theo chu kỳ và hạn thanh toán ghi tại Phần A, căn cứ bảng kê lập trên hệ thống từ số suất thực nhận. Thuế giá trị gia tăng và các khoản phụ phí, nếu có, theo ghi chú của bảng giá đã xác nhận. Phương thức thanh toán do Bên B thông báo trên hệ thống.\r\n\r\nĐiều 7. Quyền và nghĩa vụ của Bên A. Bên A cung cấp đầy đủ, chính xác thông tin người lao động và địa điểm nhận hàng; bố trí người nhận hàng theo giờ giao; thanh toán đúng hạn; phản hồi kịp thời về chất lượng suất ăn.\r\n\r\nĐiều 8. Quyền và nghĩa vụ của Bên B. Bên B cung cấp suất ăn đúng thực đơn, cơ cấu, số lượng và thời gian đã chốt; thông báo sớm cho Bên A khi không thể giao đúng hẹn; được thanh toán đầy đủ, đúng hạn theo bảng kê đã đối soát.\r\n\r\nĐiều 9. Chấm dứt hợp đồng. Hợp đồng chấm dứt khi hết thời hạn ghi tại Phần A. Mỗi bên được chấm dứt hợp đồng trước thời hạn khi báo trước cho bên kia theo số ngày báo trước ghi tại Phần A. Các suất ăn đã chốt số lượng trước ngày chấm dứt vẫn được giao và thanh toán theo hợp đồng.\r\n\r\nĐiều 10. Giải quyết tranh chấp. Tranh chấp phát sinh được hai bên thương lượng trên tinh thần hợp tác. Trường hợp không thương lượng được, một trong hai bên có quyền đưa tranh chấp ra Tòa án nhân dân có thẩm quyền để giải quyết.\r\n\r\nĐiều 11. Điều khoản chung. Hợp đồng có hiệu lực từ ngày bắt đầu ghi tại Phần A, sau khi Bên A xác nhận trên hệ thống. Hợp đồng được lập thành hai bản giấy có giá trị pháp lý như nhau, mỗi bên giữ một bản. Các vấn đề chưa quy định trong hợp đồng thực hiện theo quy định của pháp luật hiện hành.	CANCELLED	19	1	1	0	Giám đốc	Giám đốc	Cán bộ công nhân viên Công ty CP Thực phẩm Phú Thịnh	2026-07-15 10:00:00+07	\N	2026-07-20 15:00:00+07	357	\N	\N	\N	Doanh nghiệp đổi địa điểm nhà ăn trước ngày bắt đầu.	2026-07-15 08:00:00+07	\N	\N
17	HĐ-2026-0007	2026-12-14	2027-12-13	WEEK	7	Mai Thị Phương	Trần Hoa	30	Điều 1. Đối tượng hợp đồng. Bên B cung cấp suất ăn công nghiệp cho người lao động của Bên A theo phạm vi phục vụ, ngày phục vụ, địa chỉ giao hàng và thời hạn ghi tại Phần A. Số suất của từng ngày, từng ca là số lượng được chốt trên hệ thống khi ca đóng đặt món. Số suất dự kiến tại Phần A chỉ có giá trị tham khảo.\r\n\r\nĐiều 2. Thực đơn và đặt suất ăn. Bên B công bố thực đơn tuần trên hệ thống trước thời điểm mở đặt món của ca đầu tiên trong tuần. Người lao động của Bên A tự đặt suất ăn trên hệ thống trong thời gian mở đặt món của từng ca. Khi ca đóng đặt món, số lượng được chốt và là căn cứ để giao hàng và thanh toán.\r\n\r\nĐiều 3. Đơn giá và cơ cấu suất ăn. Đơn giá và cơ cấu suất ăn áp dụng theo bảng giá đã được hai bên xác nhận trên hệ thống tại ngày phục vụ. Mọi thay đổi về đơn giá hoặc cơ cấu suất ăn chỉ có hiệu lực khi Bên A xác nhận trên hệ thống và không áp dụng cho những ngày đã chốt số lượng. Đơn giá đã bao gồm chi phí vận chuyển đến địa chỉ giao hàng.\r\n\r\nĐiều 4. Giao nhận. Bên B giao suất ăn tại địa chỉ giao hàng ghi tại Phần A, đúng giờ giao của từng ca. Người nhận hàng của Bên A kiểm đếm và ghi nhận số suất thực nhận trên hệ thống. Suất ăn thiếu, hư hỏng hoặc không đạt chất lượng được hai bên ghi nhận ngay khi nhận và không tính tiền.\r\n\r\nĐiều 5. Chất lượng và an toàn thực phẩm. Bên B bảo đảm nguyên liệu có nguồn gốc rõ ràng, chế biến và vận chuyển theo quy định về an toàn thực phẩm, duy trì giấy chứng nhận cơ sở đủ điều kiện an toàn thực phẩm còn hiệu lực và lưu mẫu thức ăn theo quy định. Bên B chịu trách nhiệm trước pháp luật và bồi thường thiệt hại phát sinh do suất ăn không bảo đảm an toàn thực phẩm.\r\n\r\nĐiều 6. Thanh toán. Bên A thanh toán theo chu kỳ và hạn thanh toán ghi tại Phần A, căn cứ bảng kê lập trên hệ thống từ số suất thực nhận. Thuế giá trị gia tăng và các khoản phụ phí, nếu có, theo ghi chú của bảng giá đã xác nhận. Phương thức thanh toán do Bên B thông báo trên hệ thống.\r\n\r\nĐiều 7. Quyền và nghĩa vụ của Bên A. Bên A cung cấp đầy đủ, chính xác thông tin người lao động và địa điểm nhận hàng; bố trí người nhận hàng theo giờ giao; thanh toán đúng hạn; phản hồi kịp thời về chất lượng suất ăn.\r\n\r\nĐiều 8. Quyền và nghĩa vụ của Bên B. Bên B cung cấp suất ăn đúng thực đơn, cơ cấu, số lượng và thời gian đã chốt; thông báo sớm cho Bên A khi không thể giao đúng hẹn; được thanh toán đầy đủ, đúng hạn theo bảng kê đã đối soát.\r\n\r\nĐiều 9. Chấm dứt hợp đồng. Hợp đồng chấm dứt khi hết thời hạn ghi tại Phần A. Mỗi bên được chấm dứt hợp đồng trước thời hạn khi báo trước cho bên kia theo số ngày báo trước ghi tại Phần A. Các suất ăn đã chốt số lượng trước ngày chấm dứt vẫn được giao và thanh toán theo hợp đồng.\r\n\r\nĐiều 10. Giải quyết tranh chấp. Tranh chấp phát sinh được hai bên thương lượng trên tinh thần hợp tác. Trường hợp không thương lượng được, một trong hai bên có quyền đưa tranh chấp ra Tòa án nhân dân có thẩm quyền để giải quyết.\r\n\r\nĐiều 11. Điều khoản chung. Hợp đồng có hiệu lực từ ngày bắt đầu ghi tại Phần A, sau khi Bên A xác nhận trên hệ thống. Hợp đồng được lập thành hai bản giấy có giá trị pháp lý như nhau, mỗi bên giữ một bản. Các vấn đề chưa quy định trong hợp đồng thực hiện theo quy định của pháp luật hiện hành.	REJECTED	19	1	1	0	Giám đốc	Giám đốc	Cán bộ công nhân viên Công ty CP Thực phẩm Phú Thịnh	2026-11-24 10:00:00+07	\N	\N	\N	\N	\N	Đề nghị đổi chu kỳ thanh toán sang theo tháng và sửa người nhận hàng.	\N	2026-11-24 08:00:00+07	\N	\N
18	HĐ-2026-0008	2026-04-01	2027-03-31	MONTH	10	Hồ Quang Việt	Trần Hoa	30	Điều 1. Đối tượng hợp đồng. Bên B cung cấp suất ăn công nghiệp cho người lao động của Bên A theo phạm vi phục vụ, ngày phục vụ, địa chỉ giao hàng và thời hạn ghi tại Phần A. Số suất của từng ngày, từng ca là số lượng được chốt trên hệ thống khi ca đóng đặt món. Số suất dự kiến tại Phần A chỉ có giá trị tham khảo.\r\n\r\nĐiều 2. Thực đơn và đặt suất ăn. Bên B công bố thực đơn tuần trên hệ thống trước thời điểm mở đặt món của ca đầu tiên trong tuần. Người lao động của Bên A tự đặt suất ăn trên hệ thống trong thời gian mở đặt món của từng ca. Khi ca đóng đặt món, số lượng được chốt và là căn cứ để giao hàng và thanh toán.\r\n\r\nĐiều 3. Đơn giá và cơ cấu suất ăn. Đơn giá và cơ cấu suất ăn áp dụng theo bảng giá đã được hai bên xác nhận trên hệ thống tại ngày phục vụ. Mọi thay đổi về đơn giá hoặc cơ cấu suất ăn chỉ có hiệu lực khi Bên A xác nhận trên hệ thống và không áp dụng cho những ngày đã chốt số lượng. Đơn giá đã bao gồm chi phí vận chuyển đến địa chỉ giao hàng.\r\n\r\nĐiều 4. Giao nhận. Bên B giao suất ăn tại địa chỉ giao hàng ghi tại Phần A, đúng giờ giao của từng ca. Người nhận hàng của Bên A kiểm đếm và ghi nhận số suất thực nhận trên hệ thống. Suất ăn thiếu, hư hỏng hoặc không đạt chất lượng được hai bên ghi nhận ngay khi nhận và không tính tiền.\r\n\r\nĐiều 5. Chất lượng và an toàn thực phẩm. Bên B bảo đảm nguyên liệu có nguồn gốc rõ ràng, chế biến và vận chuyển theo quy định về an toàn thực phẩm, duy trì giấy chứng nhận cơ sở đủ điều kiện an toàn thực phẩm còn hiệu lực và lưu mẫu thức ăn theo quy định. Bên B chịu trách nhiệm trước pháp luật và bồi thường thiệt hại phát sinh do suất ăn không bảo đảm an toàn thực phẩm.\r\n\r\nĐiều 6. Thanh toán. Bên A thanh toán theo chu kỳ và hạn thanh toán ghi tại Phần A, căn cứ bảng kê lập trên hệ thống từ số suất thực nhận. Thuế giá trị gia tăng và các khoản phụ phí, nếu có, theo ghi chú của bảng giá đã xác nhận. Phương thức thanh toán do Bên B thông báo trên hệ thống.\r\n\r\nĐiều 7. Quyền và nghĩa vụ của Bên A. Bên A cung cấp đầy đủ, chính xác thông tin người lao động và địa điểm nhận hàng; bố trí người nhận hàng theo giờ giao; thanh toán đúng hạn; phản hồi kịp thời về chất lượng suất ăn.\r\n\r\nĐiều 8. Quyền và nghĩa vụ của Bên B. Bên B cung cấp suất ăn đúng thực đơn, cơ cấu, số lượng và thời gian đã chốt; thông báo sớm cho Bên A khi không thể giao đúng hẹn; được thanh toán đầy đủ, đúng hạn theo bảng kê đã đối soát.\r\n\r\nĐiều 9. Chấm dứt hợp đồng. Hợp đồng chấm dứt khi hết thời hạn ghi tại Phần A. Mỗi bên được chấm dứt hợp đồng trước thời hạn khi báo trước cho bên kia theo số ngày báo trước ghi tại Phần A. Các suất ăn đã chốt số lượng trước ngày chấm dứt vẫn được giao và thanh toán theo hợp đồng.\r\n\r\nĐiều 10. Giải quyết tranh chấp. Tranh chấp phát sinh được hai bên thương lượng trên tinh thần hợp tác. Trường hợp không thương lượng được, một trong hai bên có quyền đưa tranh chấp ra Tòa án nhân dân có thẩm quyền để giải quyết.\r\n\r\nĐiều 11. Điều khoản chung. Hợp đồng có hiệu lực từ ngày bắt đầu ghi tại Phần A, sau khi Bên A xác nhận trên hệ thống. Hợp đồng được lập thành hai bản giấy có giá trị pháp lý như nhau, mỗi bên giữ một bản. Các vấn đề chưa quy định trong hợp đồng thực hiện theo quy định của pháp luật hiện hành.	TERMINATED	20	1	1	0	Giám đốc	Giám đốc	Cán bộ công nhân viên Công ty TNHH Nhựa Việt Úc	2026-03-16 10:00:00+07	\N	2026-03-18 15:00:00+07	364	\N	\N	\N	\N	2026-03-16 08:00:00+07	2026-10-31	\N
19	HĐ-2026-0009	2027-01-04	2027-12-31	QUARTER	15	Hồ Quang Việt	Trần Hoa	30	Điều 1. Đối tượng hợp đồng. Bên B cung cấp suất ăn công nghiệp cho người lao động của Bên A theo phạm vi phục vụ, ngày phục vụ, địa chỉ giao hàng và thời hạn ghi tại Phần A. Số suất của từng ngày, từng ca là số lượng được chốt trên hệ thống khi ca đóng đặt món. Số suất dự kiến tại Phần A chỉ có giá trị tham khảo.\r\n\r\nĐiều 2. Thực đơn và đặt suất ăn. Bên B công bố thực đơn tuần trên hệ thống trước thời điểm mở đặt món của ca đầu tiên trong tuần. Người lao động của Bên A tự đặt suất ăn trên hệ thống trong thời gian mở đặt món của từng ca. Khi ca đóng đặt món, số lượng được chốt và là căn cứ để giao hàng và thanh toán.\r\n\r\nĐiều 3. Đơn giá và cơ cấu suất ăn. Đơn giá và cơ cấu suất ăn áp dụng theo bảng giá đã được hai bên xác nhận trên hệ thống tại ngày phục vụ. Mọi thay đổi về đơn giá hoặc cơ cấu suất ăn chỉ có hiệu lực khi Bên A xác nhận trên hệ thống và không áp dụng cho những ngày đã chốt số lượng. Đơn giá đã bao gồm chi phí vận chuyển đến địa chỉ giao hàng.\r\n\r\nĐiều 4. Giao nhận. Bên B giao suất ăn tại địa chỉ giao hàng ghi tại Phần A, đúng giờ giao của từng ca. Người nhận hàng của Bên A kiểm đếm và ghi nhận số suất thực nhận trên hệ thống. Suất ăn thiếu, hư hỏng hoặc không đạt chất lượng được hai bên ghi nhận ngay khi nhận và không tính tiền.\r\n\r\nĐiều 5. Chất lượng và an toàn thực phẩm. Bên B bảo đảm nguyên liệu có nguồn gốc rõ ràng, chế biến và vận chuyển theo quy định về an toàn thực phẩm, duy trì giấy chứng nhận cơ sở đủ điều kiện an toàn thực phẩm còn hiệu lực và lưu mẫu thức ăn theo quy định. Bên B chịu trách nhiệm trước pháp luật và bồi thường thiệt hại phát sinh do suất ăn không bảo đảm an toàn thực phẩm.\r\n\r\nĐiều 6. Thanh toán. Bên A thanh toán theo chu kỳ và hạn thanh toán ghi tại Phần A, căn cứ bảng kê lập trên hệ thống từ số suất thực nhận. Thuế giá trị gia tăng và các khoản phụ phí, nếu có, theo ghi chú của bảng giá đã xác nhận. Phương thức thanh toán do Bên B thông báo trên hệ thống.\r\n\r\nĐiều 7. Quyền và nghĩa vụ của Bên A. Bên A cung cấp đầy đủ, chính xác thông tin người lao động và địa điểm nhận hàng; bố trí người nhận hàng theo giờ giao; thanh toán đúng hạn; phản hồi kịp thời về chất lượng suất ăn.\r\n\r\nĐiều 8. Quyền và nghĩa vụ của Bên B. Bên B cung cấp suất ăn đúng thực đơn, cơ cấu, số lượng và thời gian đã chốt; thông báo sớm cho Bên A khi không thể giao đúng hẹn; được thanh toán đầy đủ, đúng hạn theo bảng kê đã đối soát.\r\n\r\nĐiều 9. Chấm dứt hợp đồng. Hợp đồng chấm dứt khi hết thời hạn ghi tại Phần A. Mỗi bên được chấm dứt hợp đồng trước thời hạn khi báo trước cho bên kia theo số ngày báo trước ghi tại Phần A. Các suất ăn đã chốt số lượng trước ngày chấm dứt vẫn được giao và thanh toán theo hợp đồng.\r\n\r\nĐiều 10. Giải quyết tranh chấp. Tranh chấp phát sinh được hai bên thương lượng trên tinh thần hợp tác. Trường hợp không thương lượng được, một trong hai bên có quyền đưa tranh chấp ra Tòa án nhân dân có thẩm quyền để giải quyết.\r\n\r\nĐiều 11. Điều khoản chung. Hợp đồng có hiệu lực từ ngày bắt đầu ghi tại Phần A, sau khi Bên A xác nhận trên hệ thống. Hợp đồng được lập thành hai bản giấy có giá trị pháp lý như nhau, mỗi bên giữ một bản. Các vấn đề chưa quy định trong hợp đồng thực hiện theo quy định của pháp luật hiện hành.	DRAFT	20	1	1	0	Giám đốc	Giám đốc	Cán bộ công nhân viên Công ty TNHH Nhựa Việt Úc	\N	\N	\N	\N	\N	\N	\N	\N	2026-11-30 09:05:12.032419+07	\N	\N
\.


--
-- Data for Name: contract_number_counter; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.contract_number_counter (supplier_id, year, last_no) FROM stdin;
1	2026	9
\.


--
-- Data for Name: meal_type; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.meal_type (id, name, default_open_time, default_close_time, default_delivery_time) FROM stdin;
1	Sáng	06:00:00	06:45:00	07:30:00
2	Trưa	07:00:00	09:30:00	11:00:00
3	Tối	12:00:00	15:00:00	17:30:00
6	Chiều	08:00:00	11:00:00	15:00:00
\.


--
-- Data for Name: contract_scope; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.contract_scope (id, serving_weekdays, expected_min, expected_max, contract_id, meal_type_id) FROM stdin;
1	MON,TUE,WED,THU,FRI	40	60	1	2
2	MON,TUE,WED,THU,FRI	10	25	1	3
13	MON,TUE,WED,THU,FRI	150	200	12	2
14	MON,TUE,WED,THU,FRI	150	200	13	2
15	MON,TUE,WED,THU,FRI	80	120	14	2
16	MON,TUE,WED,THU,FRI	100	150	15	2
17	MON,TUE,WED,THU,FRI	200	260	16	2
18	MON,TUE,WED,THU,FRI	200	260	17	2
19	MON,TUE,WED,THU,FRI	120	160	18	2
20	MON,TUE,WED,THU,FRI	120	160	19	2
\.


--
-- Data for Name: contract_termination_request; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.contract_termination_request (id, kind, requested_by, reason, termination_date, status, response_reason, created_at, responded_at, contract_id, requested_by_account_id, responded_by_account_id) FROM stdin;
6	CANCEL	COMPANY	Ban giám đốc lùi kế hoạch mở bếp ăn sang quý II/2027.	\N	OPEN	\N	2026-11-28 10:00:00+07	\N	14	338	\N
7	CANCEL	COMPANY	Doanh nghiệp đổi địa điểm nhà ăn trước ngày bắt đầu.	\N	ACCEPTED	\N	2026-07-28 10:00:00+07	2026-07-29 09:00:00+07	16	357	3
8	UNILATERAL	SUPPLIER	Bếp tạm ngừng phục vụ để nâng cấp dây chuyền chế biến.	2026-10-31	ACCEPTED	\N	2026-09-20 10:00:00+07	\N	18	3	\N
9	AGREEMENT	COMPANY	Công ty chuyển nhà máy ra Bình Dương.	2026-11-30	REJECTED	Đề nghị giữ hợp đồng đến hết năm để bếp sắp xếp nhân sự.	2026-10-20 10:00:00+07	2026-10-22 09:00:00+07	13	325	3
10	UNILATERAL	COMPANY	Công ty chuyển nhà máy ra Bình Dương từ tháng 01/2027.	2026-12-31	ACCEPTED	\N	2026-11-25 10:00:00+07	\N	13	325	\N
\.


--
-- Data for Name: dish; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.dish (id, code, name, description, image_file_key, status, supplier_id) FROM stdin;
7	M00007	Tôm rim thịt	Món tôm rim thịt nấu theo khẩu vị miền Nam.	\N	ACTIVE	1
16	M00016	Đậu hũ non chiên sả	Món đậu hũ non chiên sả nấu theo khẩu vị miền Nam.	\N	ACTIVE	1
17	M00017	Mì căn xào sả ớt	Món mì căn xào sả ớt nấu theo khẩu vị miền Nam.	\N	ACTIVE	1
18	M00018	Gà chay rim	Món gà chay rim nấu theo khẩu vị miền Nam.	\N	ACTIVE	1
23	M00023	Canh rau ngót thịt bằm	Món canh rau ngót thịt bằm nấu theo khẩu vị miền Nam.	\N	ACTIVE	1
26	M00026	Canh rau củ chay	Món canh rau củ chay nấu theo khẩu vị miền Nam.	\N	ACTIVE	1
27	M00027	Canh nấm chay	Món canh nấm chay nấu theo khẩu vị miền Nam.	\N	ACTIVE	1
1	M00001	Gà kho gừng	Món gà kho gừng nấu theo khẩu vị miền Nam.	dish/c3f4af45-aee2-4771-a2fa-dfb35a48bd57.jpg	ACTIVE	1
2	M00002	Cá basa kho tộ	Món cá basa kho tộ nấu theo khẩu vị miền Nam.	dish/b48c677c-2c41-44b3-9a69-a953df9d5ed0.jpg	ACTIVE	1
3	M00003	Thịt kho trứng	Món thịt kho trứng nấu theo khẩu vị miền Nam.	dish/c4cd3fc7-8b37-4003-9ee4-6239f1d9ef28.jpg	ACTIVE	1
6	M00006	Gà chiên nước mắm	Món gà chiên nước mắm nấu theo khẩu vị miền Nam.	dish/c02ebff0-cad6-4431-9adb-cd5c2120f5fb.jpg	ACTIVE	1
8	M00008	Bò kho	Món bò kho nấu theo khẩu vị miền Nam.	dish/cd80dbde-837b-4756-97f5-640860912928.jpg	ACTIVE	1
9	M00009	Vịt kho gừng	Món vịt kho gừng nấu theo khẩu vị miền Nam.	dish/9eb44ca7-86dd-4423-a04a-26888b681e26.jpg	ACTIVE	1
10	M00010	Cá lóc kho tiêu	Món cá lóc kho tiêu nấu theo khẩu vị miền Nam.	dish/e9abe95b-f46a-4821-b077-63af387522f3.jpg	ACTIVE	1
11	M00011	Thịt heo quay	Món thịt heo quay nấu theo khẩu vị miền Nam.	dish/308ba705-260b-4d38-9546-a56d86b702ca.jpg	ACTIVE	1
12	M00012	Chả cá thì là	Món chả cá thì là nấu theo khẩu vị miền Nam.	dish/6c979ff6-b748-4b4a-8afe-ac34a3da1127.jpg	ACTIVE	1
13	M00013	Đậu hũ sốt cà chua	Món đậu hũ sốt cà chua nấu theo khẩu vị miền Nam.	dish/e5da3eb0-1224-43e4-bd06-931f4ac0ab9e.jpg	ACTIVE	1
15	M00015	Chả chay kho	Món chả chay kho nấu theo khẩu vị miền Nam.	dish/51e19c99-334a-44a1-8bd3-c0fb82636684.jpg	ACTIVE	1
19	M00019	Cơm trắng	Món cơm trắng nấu theo khẩu vị miền Nam.	dish/5cbec788-90ec-467a-b8e8-0724b15aef3b.jpg	ACTIVE	1
20	M00020	Cơm gạo lứt	Món cơm gạo lứt nấu theo khẩu vị miền Nam.	dish/05ff898c-a5ed-4245-b743-b1fae51bb01b.jpg	ACTIVE	1
21	M00021	Canh chua cá	Món canh chua cá nấu theo khẩu vị miền Nam.	dish/b9d65706-0bb4-45d3-84dc-827310fa4a76.jpg	ACTIVE	1
28	M00028	Canh bí đao chay	Món canh bí đao chay nấu theo khẩu vị miền Nam.	dish/218819da-43cb-4f00-be1f-4a836055f3ac.jpg	ACTIVE	1
29	M00029	Rau muống xào tỏi	Món rau muống xào tỏi nấu theo khẩu vị miền Nam.	dish/e37e6a69-4ffa-4848-bc4f-6b22638c913f.jpg	ACTIVE	1
30	M00030	Cải thìa xào nấm	Món cải thìa xào nấm nấu theo khẩu vị miền Nam.	dish/eb768753-e54c-4ca5-be17-c67f1601445e.jpg	ACTIVE	1
31	M00031	Bắp cải xào cà chua	Món bắp cải xào cà chua nấu theo khẩu vị miền Nam.	dish/8b81efd7-99d5-4f79-bdc7-815fa053fa71.jpg	ACTIVE	1
32	M00032	Su su xào trứng	Món su su xào trứng nấu theo khẩu vị miền Nam.	dish/945615a9-8ef5-4033-80be-fe261661e175.jpg	ACTIVE	1
33	M00033	Đậu que xào thịt bò	Món đậu que xào thịt bò nấu theo khẩu vị miền Nam.	dish/010d7c61-7491-403d-8d17-1cb52216601f.jpg	ACTIVE	1
34	M00034	Rau củ xào thập cẩm	Món rau củ xào thập cẩm nấu theo khẩu vị miền Nam.	dish/7a16f514-6fde-4794-a782-d22bd55e2da3.jpg	ACTIVE	1
35	M00035	Bông cải xào nấm	Món bông cải xào nấm nấu theo khẩu vị miền Nam.	dish/24022889-1b5f-4148-a4a1-e97bfd2b6934.jpg	ACTIVE	1
40	M00040	Chè đậu xanh	Món chè đậu xanh nấu theo khẩu vị miền Nam.	dish/edc375f6-c0c5-4542-a6cf-3610f9f03b81.jpg	ACTIVE	1
41	M00041	Thanh long	Món thanh long nấu theo khẩu vị miền Nam.	dish/37eca30b-ca2a-41d5-a035-ceddde498248.jpg	ACTIVE	1
4	M00004	Sườn ram mặn	Món sườn ram mặn nấu theo khẩu vị miền Nam.	dish/04677c83-7420-46d3-9990-68b7bbd2d0ee.jpg	ACTIVE	1
5	M00005	Cá thu sốt cà	Món cá thu sốt cà nấu theo khẩu vị miền Nam.	dish/6f994f1c-f35b-4787-a1c4-875245ea516a.jpg	ACTIVE	1
14	M00014	Nấm kho tiêu	Món nấm kho tiêu nấu theo khẩu vị miền Nam.	dish/c98d8144-e08d-40ec-b13f-ea382236b4eb.jpg	ACTIVE	1
22	M00022	Canh bí đỏ thịt bằm	Món canh bí đỏ thịt bằm nấu theo khẩu vị miền Nam.	dish/ac195040-0db9-477c-a461-c006b2823a39.jpg	ACTIVE	1
24	M00024	Canh khổ qua nhồi thịt	Món canh khổ qua nhồi thịt nấu theo khẩu vị miền Nam.	dish/177198f5-8e03-4747-9c91-eb330f7749ad.jpg	ACTIVE	1
25	M00025	Canh cải thịt bằm	Món canh cải thịt bằm nấu theo khẩu vị miền Nam.	dish/f24f6bf3-b725-4b1c-9475-acc783e3dee5.jpg	ACTIVE	1
36	M00036	Giá đỗ xào hẹ	Món giá đỗ xào hẹ nấu theo khẩu vị miền Nam.	dish/24e6eb82-e576-4f2f-b19f-023a277e4869.jpg	ACTIVE	1
37	M00037	Chuối	Món chuối nấu theo khẩu vị miền Nam.	dish/d94a6920-cabf-48ba-93b6-2bee3979d8a8.jpg	ACTIVE	1
38	M00038	Dưa hấu	Món dưa hấu nấu theo khẩu vị miền Nam.	dish/59bda3ac-98c1-4def-9fc6-ce90e0ca7a18.jpg	ACTIVE	1
39	M00039	Sữa chua	Món sữa chua nấu theo khẩu vị miền Nam.	dish/1e377bb8-160d-4f99-9b5c-eaca3d7a7dc5.jpg	ACTIVE	1
\.


--
-- Data for Name: dish_category; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.dish_category (id, name, status, supplier_id) FROM stdin;
1	Món mặn	ACTIVE	1
2	Món chay	ACTIVE	1
3	Cơm	ACTIVE	1
4	Canh	ACTIVE	1
5	Canh chay	ACTIVE	1
6	Xào	ACTIVE	1
7	Xào chay	ACTIVE	1
8	Tráng miệng	ACTIVE	1
9	Món mặn	ACTIVE	2
10	Món chay	ACTIVE	2
11	Canh	ACTIVE	2
12	Tráng miệng	ACTIVE	2
13	Món mặn	ACTIVE	3
14	Món chay	ACTIVE	3
15	Canh	ACTIVE	3
16	Tráng miệng	ACTIVE	3
17	Món mặn	ACTIVE	4
18	Món chay	ACTIVE	4
19	Canh	ACTIVE	4
20	Tráng miệng	ACTIVE	4
21	Món mặn	ACTIVE	5
22	Món chay	ACTIVE	5
23	Canh	ACTIVE	5
24	Tráng miệng	ACTIVE	5
25	Món mặn	ACTIVE	6
26	Món chay	ACTIVE	6
27	Canh	ACTIVE	6
28	Tráng miệng	ACTIVE	6
29	Món mặn	ACTIVE	7
30	Món chay	ACTIVE	7
31	Canh	ACTIVE	7
32	Tráng miệng	ACTIVE	7
33	Món mặn	ACTIVE	8
34	Món chay	ACTIVE	8
35	Canh	ACTIVE	8
36	Tráng miệng	ACTIVE	8
37	Món mặn	ACTIVE	9
38	Món chay	ACTIVE	9
39	Canh	ACTIVE	9
40	Tráng miệng	ACTIVE	9
41	Món mặn	ACTIVE	10
42	Món chay	ACTIVE	10
43	Canh	ACTIVE	10
44	Tráng miệng	ACTIVE	10
45	Món mặn	ACTIVE	11
46	Món chay	ACTIVE	11
47	Canh	ACTIVE	11
48	Tráng miệng	ACTIVE	11
49	Món mặn	ACTIVE	12
50	Món chay	ACTIVE	12
51	Canh	ACTIVE	12
52	Tráng miệng	ACTIVE	12
53	Món mặn	ACTIVE	13
54	Món chay	ACTIVE	13
55	Canh	ACTIVE	13
56	Tráng miệng	ACTIVE	13
57	Món mặn	ACTIVE	14
58	Món chay	ACTIVE	14
59	Canh	ACTIVE	14
60	Tráng miệng	ACTIVE	14
\.


--
-- Data for Name: dish_structure_item; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.dish_structure_item (id, display_name, status, dish_category_id) FROM stdin;
1	Món mặn 1	ACTIVE	1
2	Món mặn 2	ACTIVE	1
3	Món chay 1	ACTIVE	2
4	Món chay 2	ACTIVE	2
5	Cơm 1	ACTIVE	3
6	Cơm 2	ACTIVE	3
7	Canh 1	ACTIVE	4
8	Canh chay 1	ACTIVE	5
9	Xào 1	ACTIVE	6
10	Xào chay 1	ACTIVE	7
11	Tráng miệng 1	ACTIVE	8
\.


--
-- Data for Name: meal_shift; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.meal_shift (id, open_day_offset, open_time, close_time, delivery_time, contract_id, meal_type_id, close_day_offset) FROM stdin;
1	-1	14:00:00	09:30:00	11:00:00	1	2	0
2	-1	14:00:00	15:00:00	17:30:00	1	3	0
4	-1	14:00:00	09:30:00	11:30:00	13	2	0
\.


--
-- Data for Name: serving_menu; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.serving_menu (id, name, package_code, applicable_weekdays, meal_shift_id, deleted_at) FROM stdin;
1	Suất thường	G00001	MON,TUE,WED,THU,FRI	1	\N
2	Suất cao cấp	G00002	MON,WED,FRI	1	\N
3	Suất thường	G00001	MON,TUE,WED,THU,FRI	2	\N
5	Suất thường	G00001	MON,TUE,WED,THU,FRI	4	\N
\.


--
-- Data for Name: default_dish; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.default_dish (id, serving_menu_id, dish_structure_item_id, dish_id) FROM stdin;
1	1	5	19
2	1	6	19
3	1	7	22
4	1	8	26
5	2	5	19
6	2	11	37
7	3	5	19
8	3	6	19
\.


--
-- Data for Name: delivery_address; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.delivery_address (id, point_name, receiver_name, receiver_phone, note, contract_id, address_id) FROM stdin;
1	Nhà ăn tầng 1	Nguyễn Minh	0909123456	Giao tại cổng số 2, gọi trước 10 phút.	1	3
12	Nhà ăn xưởng may số 2	Lý Thanh Hải	0907000701	Giao tại cửa sau, gọi trước 15 phút.	12	59
13	Nhà ăn xưởng may số 2	Lý Thanh Hải	0907000701	Giao tại cửa sau, gọi trước 15 phút.	13	60
14	Căn tin nhà máy	Phạm Minh Quang	0907000802	Giao tại cửa sau, gọi trước 15 phút.	14	61
15	Phòng ăn kho A	Trịnh Bảo Ngọc	0907000903	Giao tại cửa sau, gọi trước 15 phút.	15	62
16	Nhà ăn khu B	Mai Thị Phương	0907001105	Giao tại cửa sau, gọi trước 15 phút.	16	63
17	Nhà ăn khu C	Mai Thị Phương	0907001105	Giao tại cửa sau, gọi trước 15 phút.	17	64
18	Nhà ăn xưởng ép	Hồ Quang Việt	0907001206	Giao tại cửa sau, gọi trước 15 phút.	18	65
19	Nhà ăn xưởng ép	Hồ Quang Việt	0907001206	Giao tại cửa sau, gọi trước 15 phút.	19	66
\.


--
-- Data for Name: dish_dish_category; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.dish_dish_category (dish_id, dish_category_id) FROM stdin;
1	1
2	1
3	1
4	1
5	1
6	1
7	1
8	1
9	1
10	1
11	1
12	1
13	2
14	2
15	2
16	2
17	2
18	2
19	3
20	3
21	4
22	4
23	4
24	4
25	4
26	5
27	5
28	5
29	6
30	6
31	6
32	6
33	6
34	7
35	7
36	7
37	8
38	8
39	8
40	8
41	8
\.


--
-- Data for Name: document_number_counter; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.document_number_counter (supplier_id, prefix, year, last_no) FROM stdin;
1	BK	2026	6
1	PM	2026	6
\.


--
-- Data for Name: invitation; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.invitation (id, contact_name, contact_phone, contact_email, request_sample_menu, request_price_list, message, status, company_id, supplier_id, created_at, responded_at, decline_reason, version) FROM stdin;
1	Nguyễn Minh	0909123456	congty.demo@example.test	t	t	Công ty cần suất ăn trưa và tối cho khoảng 60 nhân viên tại Quận 7.	ACCEPTED	1	1	2026-11-23 17:03:48.962654+07	2026-10-26 09:00:00+07	\N	0
2	Lê Quốc Bảo	0920000313	congty2.demo@example.test	t	t	Cần suất ăn trưa cho 200 công nhân.	ACCEPTED	2	1	2026-11-18 09:00:00+07	2026-11-19 10:00:00+07	\N	0
3	Phạm Thu Hà	09300002	congty3.demo@example.test	t	t	Chúng tôi muốn tìm hiểu dịch vụ suất ăn cho nhân viên văn phòng.	SENT	3	1	2026-11-26 08:00:00+07	\N	\N	0
4	Võ Thanh Tùng	09300003	congty4.demo@example.test	t	t	Chúng tôi muốn tìm hiểu dịch vụ suất ăn cho nhân viên văn phòng.	VIEWED	4	1	2026-11-27 08:00:00+07	\N	\N	0
5	Đặng Ngọc Lan	0940000004	congty5.demo@example.test	f	t	Cần 90 suất trưa tại Thủ Đức.	DECLINED	5	1	2026-11-10 08:00:00+07	2026-11-11 09:00:00+07	Khu vực Thủ Đức nằm ngoài phạm vi giao hàng hiện tại.	0
6	Nguyễn Minh	0909123456	congty.demo@example.test	t	t	Tìm thêm nhà cung cấp suất ăn tối.	SENT	1	2	2026-11-26 09:00:00+07	\N	\N	0
7	Nguyễn Minh	0909123456	congty.demo@example.test	f	t	Báo giá suất ăn trưa.	DECLINED	1	3	2026-10-20 09:00:00+07	2026-10-21 09:00:00+07	Đã đủ công suất trong quý này.	0
20	Lý Thanh Hải	0907000701	congty7.demo@example.test	t	t	Cần suất ăn trưa cho khoảng 180 công nhân ca ngày.	ACCEPTED	31	1	2026-05-10 09:00:00+07	2026-05-11 11:00:00+07	\N	0
21	Phạm Minh Quang	0907000802	congty8.demo@example.test	t	t	Nhà máy mới cần suất ăn trưa từ tháng 12.	ACCEPTED	32	1	2026-11-05 09:00:00+07	2026-11-06 11:00:00+07	\N	0
22	Trịnh Bảo Ngọc	0907000903	congty9.demo@example.test	t	t	Cần suất trưa cho kho Quận 7.	ACCEPTED	33	1	2026-11-10 09:00:00+07	2026-11-11 11:00:00+07	\N	0
23	Đoàn Văn Thành	0907001004	congty10.demo@example.test	t	t	Xin báo giá suất ăn trưa cho xưởng cơ khí.	ACCEPTED	34	1	2026-11-20 09:00:00+07	2026-11-21 11:00:00+07	\N	0
24	Mai Thị Phương	0907001105	congty11.demo@example.test	t	t	Cần suất ăn trưa cho nhân viên nhà máy.	ACCEPTED	35	1	2026-07-01 09:00:00+07	2026-07-02 11:00:00+07	\N	0
25	Hồ Quang Việt	0907001206	congty12.demo@example.test	t	t	Cần suất trưa cho xưởng ép nhựa.	ACCEPTED	36	1	2026-03-02 09:00:00+07	2026-03-03 11:00:00+07	\N	0
26	Đặng Ngọc Lan	0940000004	congty5.demo@example.test	t	t	Cần suất ăn ca đêm cho kho Thủ Đức.	ACCEPTED	5	4	2026-02-10 09:00:00+07	2026-02-11 11:00:00+07	\N	0
27	Phạm Minh Quang	0907000802	congty8.demo@example.test	t	t	Tham khảo thêm nhà cung cấp suất trưa.	CANCELLED	32	5	2026-11-01 09:00:00+07	\N	\N	0
28	Đoàn Văn Thành	0907001004	congty10.demo@example.test	f	t	Xin báo giá suất ăn trưa.	VIEWED	34	6	2026-11-26 09:00:00+07	\N	\N	0
\.


--
-- Data for Name: weekly_menu; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.weekly_menu (id, week_start_date, status, contract_id, version, created_at, published_at) FROM stdin;
1	2026-11-02	PUBLISHED	1	0	2026-10-26 09:00:00+07	2026-10-29 16:00:00+07
2	2026-11-09	PUBLISHED	1	0	2026-11-02 09:00:00+07	2026-11-05 16:00:00+07
3	2026-11-16	PUBLISHED	1	0	2026-11-09 09:00:00+07	2026-11-12 16:00:00+07
4	2026-11-23	PUBLISHED	1	0	2026-11-16 09:00:00+07	2026-11-19 16:00:00+07
5	2026-11-30	PUBLISHED	1	0	2026-11-23 09:00:00+07	2026-11-26 16:00:00+07
6	2026-12-07	DRAFT	1	0	2026-11-30 09:00:00+07	\N
8	2026-11-02	PUBLISHED	13	0	2026-10-26 09:00:00+07	2026-10-29 16:00:00+07
9	2026-11-09	PUBLISHED	13	0	2026-11-02 09:00:00+07	2026-11-05 16:00:00+07
10	2026-11-16	PUBLISHED	13	0	2026-11-09 09:00:00+07	2026-11-12 16:00:00+07
11	2026-11-23	PUBLISHED	13	0	2026-11-16 09:00:00+07	2026-11-19 16:00:00+07
12	2026-11-30	PUBLISHED	13	0	2026-11-23 09:00:00+07	2026-11-26 16:00:00+07
\.


--
-- Data for Name: shift_day; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.shift_day (id, service_date, opened, closed, weekly_menu_id, meal_shift_id, open_at, close_at, delivery_at) FROM stdin;
1	2026-11-02	t	t	1	1	2026-11-01 14:00:00+07	2026-11-02 09:30:00+07	2026-11-02 11:00:00+07
2	2026-11-02	t	t	1	2	2026-11-01 14:00:00+07	2026-11-02 15:00:00+07	2026-11-02 17:30:00+07
3	2026-11-03	t	t	1	1	2026-11-02 14:00:00+07	2026-11-03 09:30:00+07	2026-11-03 11:00:00+07
4	2026-11-03	t	t	1	2	2026-11-02 14:00:00+07	2026-11-03 15:00:00+07	2026-11-03 17:30:00+07
5	2026-11-04	t	t	1	1	2026-11-03 14:00:00+07	2026-11-04 09:30:00+07	2026-11-04 11:00:00+07
6	2026-11-04	t	t	1	2	2026-11-03 14:00:00+07	2026-11-04 15:00:00+07	2026-11-04 17:30:00+07
7	2026-11-05	t	t	1	1	2026-11-04 14:00:00+07	2026-11-05 09:30:00+07	2026-11-05 11:00:00+07
8	2026-11-05	t	t	1	2	2026-11-04 14:00:00+07	2026-11-05 15:00:00+07	2026-11-05 17:30:00+07
9	2026-11-06	t	t	1	1	2026-11-05 14:00:00+07	2026-11-06 09:30:00+07	2026-11-06 11:00:00+07
10	2026-11-06	t	t	1	2	2026-11-05 14:00:00+07	2026-11-06 15:00:00+07	2026-11-06 17:30:00+07
11	2026-11-09	t	t	2	1	2026-11-08 14:00:00+07	2026-11-09 09:30:00+07	2026-11-09 11:00:00+07
12	2026-11-09	t	t	2	2	2026-11-08 14:00:00+07	2026-11-09 15:00:00+07	2026-11-09 17:30:00+07
13	2026-11-10	t	t	2	1	2026-11-09 14:00:00+07	2026-11-10 09:30:00+07	2026-11-10 11:00:00+07
14	2026-11-10	t	t	2	2	2026-11-09 14:00:00+07	2026-11-10 15:00:00+07	2026-11-10 17:30:00+07
15	2026-11-11	t	t	2	1	2026-11-10 14:00:00+07	2026-11-11 09:30:00+07	2026-11-11 11:00:00+07
16	2026-11-11	t	t	2	2	2026-11-10 14:00:00+07	2026-11-11 15:00:00+07	2026-11-11 17:30:00+07
17	2026-11-12	t	t	2	1	2026-11-11 14:00:00+07	2026-11-12 09:30:00+07	2026-11-12 11:00:00+07
18	2026-11-12	t	t	2	2	2026-11-11 14:00:00+07	2026-11-12 15:00:00+07	2026-11-12 17:30:00+07
19	2026-11-13	t	t	2	1	2026-11-12 14:00:00+07	2026-11-13 09:30:00+07	2026-11-13 11:00:00+07
20	2026-11-13	t	t	2	2	2026-11-12 14:00:00+07	2026-11-13 15:00:00+07	2026-11-13 17:30:00+07
21	2026-11-16	t	t	3	1	2026-11-15 14:00:00+07	2026-11-16 09:30:00+07	2026-11-16 11:00:00+07
22	2026-11-16	t	t	3	2	2026-11-15 14:00:00+07	2026-11-16 15:00:00+07	2026-11-16 17:30:00+07
23	2026-11-17	t	t	3	1	2026-11-16 14:00:00+07	2026-11-17 09:30:00+07	2026-11-17 11:00:00+07
24	2026-11-17	t	t	3	2	2026-11-16 14:00:00+07	2026-11-17 15:00:00+07	2026-11-17 17:30:00+07
25	2026-11-18	t	t	3	1	2026-11-17 14:00:00+07	2026-11-18 09:30:00+07	2026-11-18 11:00:00+07
26	2026-11-18	t	t	3	2	2026-11-17 14:00:00+07	2026-11-18 15:00:00+07	2026-11-18 17:30:00+07
27	2026-11-19	t	t	3	1	2026-11-18 14:00:00+07	2026-11-19 09:30:00+07	2026-11-19 11:00:00+07
28	2026-11-19	t	t	3	2	2026-11-18 14:00:00+07	2026-11-19 15:00:00+07	2026-11-19 17:30:00+07
29	2026-11-20	t	t	3	1	2026-11-19 14:00:00+07	2026-11-20 09:30:00+07	2026-11-20 11:00:00+07
30	2026-11-20	t	t	3	2	2026-11-19 14:00:00+07	2026-11-20 15:00:00+07	2026-11-20 17:30:00+07
31	2026-11-23	t	t	4	1	2026-11-22 14:00:00+07	2026-11-23 09:30:00+07	2026-11-23 11:00:00+07
32	2026-11-23	t	t	4	2	2026-11-22 14:00:00+07	2026-11-23 15:00:00+07	2026-11-23 17:30:00+07
33	2026-11-24	t	t	4	1	2026-11-23 14:00:00+07	2026-11-24 09:30:00+07	2026-11-24 11:00:00+07
34	2026-11-24	t	t	4	2	2026-11-23 14:00:00+07	2026-11-24 15:00:00+07	2026-11-24 17:30:00+07
35	2026-11-25	t	t	4	1	2026-11-24 14:00:00+07	2026-11-25 09:30:00+07	2026-11-25 11:00:00+07
36	2026-11-25	t	t	4	2	2026-11-24 14:00:00+07	2026-11-25 15:00:00+07	2026-11-25 17:30:00+07
37	2026-11-26	t	t	4	1	2026-11-25 14:00:00+07	2026-11-26 09:30:00+07	2026-11-26 11:00:00+07
38	2026-11-26	t	t	4	2	2026-11-25 14:00:00+07	2026-11-26 15:00:00+07	2026-11-26 17:30:00+07
39	2026-11-27	t	t	4	1	2026-11-26 14:00:00+07	2026-11-27 09:30:00+07	2026-11-27 11:00:00+07
40	2026-11-27	t	t	4	2	2026-11-26 14:00:00+07	2026-11-27 15:00:00+07	2026-11-27 17:30:00+07
41	2026-11-30	f	f	5	1	2026-11-29 14:00:00+07	2026-11-30 09:30:00+07	2026-11-30 11:00:00+07
42	2026-11-30	f	f	5	2	2026-11-29 14:00:00+07	2026-11-30 15:00:00+07	2026-11-30 17:30:00+07
43	2026-12-01	f	f	5	1	2026-11-30 14:00:00+07	2026-12-01 09:30:00+07	2026-12-01 11:00:00+07
44	2026-12-01	f	f	5	2	2026-11-30 14:00:00+07	2026-12-01 15:00:00+07	2026-12-01 17:30:00+07
45	2026-12-02	f	f	5	1	2026-12-01 14:00:00+07	2026-12-02 09:30:00+07	2026-12-02 11:00:00+07
46	2026-12-02	f	f	5	2	2026-12-01 14:00:00+07	2026-12-02 15:00:00+07	2026-12-02 17:30:00+07
47	2026-12-03	f	f	5	1	2026-12-02 14:00:00+07	2026-12-03 09:30:00+07	2026-12-03 11:00:00+07
48	2026-12-03	f	f	5	2	2026-12-02 14:00:00+07	2026-12-03 15:00:00+07	2026-12-03 17:30:00+07
49	2026-12-04	f	f	5	1	2026-12-03 14:00:00+07	2026-12-04 09:30:00+07	2026-12-04 11:00:00+07
50	2026-12-04	f	f	5	2	2026-12-03 14:00:00+07	2026-12-04 15:00:00+07	2026-12-04 17:30:00+07
51	2026-12-07	f	f	6	1	2026-12-06 14:00:00+07	2026-12-07 09:30:00+07	2026-12-07 11:00:00+07
52	2026-12-07	f	f	6	2	2026-12-06 14:00:00+07	2026-12-07 15:00:00+07	2026-12-07 17:30:00+07
53	2026-12-08	f	f	6	1	2026-12-07 14:00:00+07	2026-12-08 09:30:00+07	2026-12-08 11:00:00+07
54	2026-12-08	f	f	6	2	2026-12-07 14:00:00+07	2026-12-08 15:00:00+07	2026-12-08 17:30:00+07
55	2026-12-09	f	f	6	1	2026-12-08 14:00:00+07	2026-12-09 09:30:00+07	2026-12-09 11:00:00+07
56	2026-12-09	f	f	6	2	2026-12-08 14:00:00+07	2026-12-09 15:00:00+07	2026-12-09 17:30:00+07
57	2026-12-10	f	f	6	1	2026-12-09 14:00:00+07	2026-12-10 09:30:00+07	2026-12-10 11:00:00+07
58	2026-12-10	f	f	6	2	2026-12-09 14:00:00+07	2026-12-10 15:00:00+07	2026-12-10 17:30:00+07
59	2026-12-11	f	f	6	1	2026-12-10 14:00:00+07	2026-12-11 09:30:00+07	2026-12-11 11:00:00+07
60	2026-12-11	f	f	6	2	2026-12-10 14:00:00+07	2026-12-11 15:00:00+07	2026-12-11 17:30:00+07
62	2026-11-02	t	t	8	4	2026-11-01 14:00:00+07	2026-11-02 09:30:00+07	2026-11-02 11:30:00+07
63	2026-11-03	t	t	8	4	2026-11-02 14:00:00+07	2026-11-03 09:30:00+07	2026-11-03 11:30:00+07
64	2026-11-04	t	t	8	4	2026-11-03 14:00:00+07	2026-11-04 09:30:00+07	2026-11-04 11:30:00+07
65	2026-11-05	t	t	8	4	2026-11-04 14:00:00+07	2026-11-05 09:30:00+07	2026-11-05 11:30:00+07
66	2026-11-06	t	t	8	4	2026-11-05 14:00:00+07	2026-11-06 09:30:00+07	2026-11-06 11:30:00+07
67	2026-11-09	t	t	9	4	2026-11-08 14:00:00+07	2026-11-09 09:30:00+07	2026-11-09 11:30:00+07
68	2026-11-10	t	t	9	4	2026-11-09 14:00:00+07	2026-11-10 09:30:00+07	2026-11-10 11:30:00+07
69	2026-11-11	t	t	9	4	2026-11-10 14:00:00+07	2026-11-11 09:30:00+07	2026-11-11 11:30:00+07
70	2026-11-12	t	t	9	4	2026-11-11 14:00:00+07	2026-11-12 09:30:00+07	2026-11-12 11:30:00+07
71	2026-11-13	t	t	9	4	2026-11-12 14:00:00+07	2026-11-13 09:30:00+07	2026-11-13 11:30:00+07
72	2026-11-16	t	t	10	4	2026-11-15 14:00:00+07	2026-11-16 09:30:00+07	2026-11-16 11:30:00+07
73	2026-11-17	t	t	10	4	2026-11-16 14:00:00+07	2026-11-17 09:30:00+07	2026-11-17 11:30:00+07
74	2026-11-18	t	t	10	4	2026-11-17 14:00:00+07	2026-11-18 09:30:00+07	2026-11-18 11:30:00+07
75	2026-11-19	t	t	10	4	2026-11-18 14:00:00+07	2026-11-19 09:30:00+07	2026-11-19 11:30:00+07
76	2026-11-20	t	t	10	4	2026-11-19 14:00:00+07	2026-11-20 09:30:00+07	2026-11-20 11:30:00+07
77	2026-11-23	t	t	11	4	2026-11-22 14:00:00+07	2026-11-23 09:30:00+07	2026-11-23 11:30:00+07
78	2026-11-24	t	t	11	4	2026-11-23 14:00:00+07	2026-11-24 09:30:00+07	2026-11-24 11:30:00+07
79	2026-11-25	t	t	11	4	2026-11-24 14:00:00+07	2026-11-25 09:30:00+07	2026-11-25 11:30:00+07
80	2026-11-26	t	t	11	4	2026-11-25 14:00:00+07	2026-11-26 09:30:00+07	2026-11-26 11:30:00+07
81	2026-11-27	t	t	11	4	2026-11-26 14:00:00+07	2026-11-27 09:30:00+07	2026-11-27 11:30:00+07
82	2026-11-30	f	f	12	4	2026-11-29 14:00:00+07	2026-11-30 09:30:00+07	2026-11-30 11:30:00+07
83	2026-12-01	f	f	12	4	2026-11-30 14:00:00+07	2026-12-01 09:30:00+07	2026-12-01 11:30:00+07
84	2026-12-02	f	f	12	4	2026-12-01 14:00:00+07	2026-12-02 09:30:00+07	2026-12-02 11:30:00+07
85	2026-12-03	f	f	12	4	2026-12-02 14:00:00+07	2026-12-03 09:30:00+07	2026-12-03 11:30:00+07
86	2026-12-04	f	f	12	4	2026-12-03 14:00:00+07	2026-12-04 09:30:00+07	2026-12-04 11:30:00+07
\.


--
-- Data for Name: statement; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.statement (id, period_start, period_end, total_amount, due_date, status, overdue, contract_id, supplier_id, statement_no, created_at, created_by_id, sent_at, sent_by_id, paid_amount, version) FROM stdin;
1	2026-11-02	2026-11-08	11550000	2026-11-15	PAID	f	1	1	BK-2026-00001	2026-11-09 08:30:00+07	3	2026-11-09 09:00:00+07	3	11550000	0
2	2026-11-09	2026-11-15	11480000	2026-11-22	PAID	f	1	1	BK-2026-00002	2026-11-16 08:30:00+07	3	2026-11-16 09:00:00+07	3	11480000	0
3	2026-11-16	2026-11-22	11435000	2026-11-29	PARTIALLY_PAID	f	1	1	BK-2026-00003	2026-11-23 08:30:00+07	3	2026-11-23 09:00:00+07	3	5718000	0
4	2026-11-02	2026-11-08	27136000	2026-11-15	PAID	f	13	1	BK-2026-00004	2026-11-09 08:45:00+07	3	2026-11-09 09:15:00+07	3	27136000	0
5	2026-11-09	2026-11-15	26880000	2026-11-22	UNPAID	t	13	1	BK-2026-00005	2026-11-16 08:45:00+07	3	2026-11-16 09:15:00+07	3	0	0
6	2026-11-16	2026-11-22	26912000	2026-11-29	DRAFT	f	13	1	BK-2026-00006	2026-11-23 08:45:00+07	3	\N	\N	0	0
\.


--
-- Data for Name: meal_order; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.meal_order (id, order_code, service_date, type, status, delivery_address_snapshot, delivered_at, delivered_time_by_company, contract_id, shift_day_id, statement_id, seq_no, receiver_name, receiver_phone, delivery_instruction, expected_delivery_at, dispatched_at, completed_at, completed_by_type, confirmed_by_id, delivery_note, receipt_note, total_amount, version) FROM stdin;
31	HĐ-2026-0001-20261123-01	2026-11-23	REGULAR	COMPLETED	Nhà ăn tầng 1, Lô B3, KCX Tân Thuận, Phường Tân Thuận, Thành phố Hồ Chí Minh	2026-11-23 10:52:00+07	f	1	31	\N	1	Nguyễn Minh	0909123456	Giao tại cổng số 2, gọi trước 10 phút.	2026-11-23 11:00:00+07	2026-11-23 10:15:00+07	2026-11-23 11:20:00+07	COMPANY	2	\N	\N	1825000	0
32	HĐ-2026-0001-20261123-02	2026-11-23	REGULAR	COMPLETED	Nhà ăn tầng 1, Lô B3, KCX Tân Thuận, Phường Tân Thuận, Thành phố Hồ Chí Minh	2026-11-23 17:20:00+07	f	1	32	\N	2	Nguyễn Minh	0909123456	Giao tại cổng số 2, gọi trước 10 phút.	2026-11-23 17:30:00+07	2026-11-23 16:45:00+07	2026-11-23 17:45:00+07	COMPANY	2	\N	\N	490000	0
33	HĐ-2026-0001-20261124-01	2026-11-24	REGULAR	COMPLETED	Nhà ăn tầng 1, Lô B3, KCX Tân Thuận, Phường Tân Thuận, Thành phố Hồ Chí Minh	2026-11-24 10:52:00+07	f	1	33	\N	1	Nguyễn Minh	0909123456	Giao tại cổng số 2, gọi trước 10 phút.	2026-11-24 11:00:00+07	2026-11-24 10:15:00+07	2026-11-24 11:20:00+07	COMPANY	2	\N	\N	1750000	0
34	HĐ-2026-0001-20261124-02	2026-11-24	REGULAR	COMPLETED	Nhà ăn tầng 1, Lô B3, KCX Tân Thuận, Phường Tân Thuận, Thành phố Hồ Chí Minh	2026-11-24 17:20:00+07	f	1	34	\N	2	Nguyễn Minh	0909123456	Giao tại cổng số 2, gọi trước 10 phút.	2026-11-24 17:30:00+07	2026-11-24 16:45:00+07	2026-11-24 17:45:00+07	COMPANY	2	\N	\N	490000	0
35	HĐ-2026-0001-20261125-01	2026-11-25	REGULAR	COMPLETED	Nhà ăn tầng 1, Lô B3, KCX Tân Thuận, Phường Tân Thuận, Thành phố Hồ Chí Minh	2026-11-25 10:52:00+07	f	1	35	\N	1	Nguyễn Minh	0909123456	Giao tại cổng số 2, gọi trước 10 phút.	2026-11-25 11:00:00+07	2026-11-25 10:15:00+07	2026-11-25 11:20:00+07	COMPANY	2	\N	\N	1870000	0
36	HĐ-2026-0001-20261125-02	2026-11-25	REGULAR	COMPLETED	Nhà ăn tầng 1, Lô B3, KCX Tân Thuận, Phường Tân Thuận, Thành phố Hồ Chí Minh	2026-11-25 17:20:00+07	f	1	36	\N	2	Nguyễn Minh	0909123456	Giao tại cổng số 2, gọi trước 10 phút.	2026-11-25 17:30:00+07	2026-11-25 16:45:00+07	2026-11-25 17:45:00+07	COMPANY	2	\N	\N	525000	0
37	HĐ-2026-0001-20261126-01	2026-11-26	REGULAR	COMPLETED	Nhà ăn tầng 1, Lô B3, KCX Tân Thuận, Phường Tân Thuận, Thành phố Hồ Chí Minh	2026-11-26 10:52:00+07	f	1	37	\N	1	Nguyễn Minh	0909123456	Giao tại cổng số 2, gọi trước 10 phút.	2026-11-26 11:00:00+07	2026-11-26 10:15:00+07	2026-11-26 11:20:00+07	COMPANY	2	\N	\N	1715000	0
38	HĐ-2026-0001-20261126-02	2026-11-26	REGULAR	COMPLETED	Nhà ăn tầng 1, Lô B3, KCX Tân Thuận, Phường Tân Thuận, Thành phố Hồ Chí Minh	2026-11-26 17:20:00+07	f	1	38	\N	2	Nguyễn Minh	0909123456	Giao tại cổng số 2, gọi trước 10 phút.	2026-11-26 17:30:00+07	2026-11-26 16:45:00+07	2026-11-26 17:45:00+07	COMPANY	2	\N	\N	525000	0
39	HĐ-2026-0001-20261127-01	2026-11-27	REGULAR	DELIVERED	Nhà ăn tầng 1, Lô B3, KCX Tân Thuận, Phường Tân Thuận, Thành phố Hồ Chí Minh	2026-11-27 10:52:00+07	f	1	39	\N	1	Nguyễn Minh	0909123456	Giao tại cổng số 2, gọi trước 10 phút.	2026-11-27 11:00:00+07	2026-11-27 10:15:00+07	\N	\N	\N	\N	\N	1825000	0
40	HĐ-2026-0001-20261127-02	2026-11-27	REGULAR	DELIVERED	Nhà ăn tầng 1, Lô B3, KCX Tân Thuận, Phường Tân Thuận, Thành phố Hồ Chí Minh	2026-11-27 17:20:00+07	f	1	40	\N	2	Nguyễn Minh	0909123456	Giao tại cổng số 2, gọi trước 10 phút.	2026-11-27 17:30:00+07	2026-11-27 16:45:00+07	\N	\N	\N	\N	\N	490000	0
1	HĐ-2026-0001-20261102-01	2026-11-02	REGULAR	COMPLETED	Nhà ăn tầng 1, Lô B3, KCX Tân Thuận, Phường Tân Thuận, Thành phố Hồ Chí Minh	2026-11-02 10:52:00+07	f	1	1	1	1	Nguyễn Minh	0909123456	Giao tại cổng số 2, gọi trước 10 phút.	2026-11-02 11:00:00+07	2026-11-02 10:15:00+07	2026-11-02 11:20:00+07	COMPANY	2	\N	\N	1835000	0
2	HĐ-2026-0001-20261102-02	2026-11-02	REGULAR	COMPLETED	Nhà ăn tầng 1, Lô B3, KCX Tân Thuận, Phường Tân Thuận, Thành phố Hồ Chí Minh	2026-11-02 17:20:00+07	f	1	2	1	2	Nguyễn Minh	0909123456	Giao tại cổng số 2, gọi trước 10 phút.	2026-11-02 17:30:00+07	2026-11-02 16:45:00+07	2026-11-02 17:45:00+07	COMPANY	2	\N	\N	525000	0
3	HĐ-2026-0001-20261103-01	2026-11-03	REGULAR	COMPLETED	Nhà ăn tầng 1, Lô B3, KCX Tân Thuận, Phường Tân Thuận, Thành phố Hồ Chí Minh	2026-11-03 10:52:00+07	f	1	3	1	1	Nguyễn Minh	0909123456	Giao tại cổng số 2, gọi trước 10 phút.	2026-11-03 11:00:00+07	2026-11-03 10:15:00+07	2026-11-03 11:20:00+07	COMPANY	2	\N	\N	1715000	0
4	HĐ-2026-0001-20261103-02	2026-11-03	REGULAR	COMPLETED	Nhà ăn tầng 1, Lô B3, KCX Tân Thuận, Phường Tân Thuận, Thành phố Hồ Chí Minh	2026-11-03 17:20:00+07	f	1	4	1	2	Nguyễn Minh	0909123456	Giao tại cổng số 2, gọi trước 10 phút.	2026-11-03 17:30:00+07	2026-11-03 16:45:00+07	2026-11-03 17:45:00+07	COMPANY	2	\N	\N	490000	0
5	HĐ-2026-0001-20261104-01	2026-11-04	REGULAR	COMPLETED	Nhà ăn tầng 1, Lô B3, KCX Tân Thuận, Phường Tân Thuận, Thành phố Hồ Chí Minh	2026-11-04 10:52:00+07	f	1	5	1	1	Nguyễn Minh	0909123456	Giao tại cổng số 2, gọi trước 10 phút.	2026-11-04 11:00:00+07	2026-11-04 10:15:00+07	2026-11-04 11:20:00+07	COMPANY	2	\N	\N	1870000	0
6	HĐ-2026-0001-20261104-02	2026-11-04	REGULAR	COMPLETED	Nhà ăn tầng 1, Lô B3, KCX Tân Thuận, Phường Tân Thuận, Thành phố Hồ Chí Minh	2026-11-04 17:20:00+07	f	1	6	1	2	Nguyễn Minh	0909123456	Giao tại cổng số 2, gọi trước 10 phút.	2026-11-04 17:30:00+07	2026-11-04 16:45:00+07	2026-11-04 17:45:00+07	COMPANY	2	\N	\N	490000	0
7	HĐ-2026-0001-20261105-01	2026-11-05	REGULAR	COMPLETED	Nhà ăn tầng 1, Lô B3, KCX Tân Thuận, Phường Tân Thuận, Thành phố Hồ Chí Minh	2026-11-05 10:52:00+07	f	1	7	1	1	Nguyễn Minh	0909123456	Giao tại cổng số 2, gọi trước 10 phút.	2026-11-05 11:00:00+07	2026-11-05 10:15:00+07	2026-11-05 11:20:00+07	COMPANY	2	\N	\N	1750000	0
8	HĐ-2026-0001-20261105-02	2026-11-05	REGULAR	COMPLETED	Nhà ăn tầng 1, Lô B3, KCX Tân Thuận, Phường Tân Thuận, Thành phố Hồ Chí Minh	2026-11-05 17:20:00+07	f	1	8	1	2	Nguyễn Minh	0909123456	Giao tại cổng số 2, gọi trước 10 phút.	2026-11-05 17:30:00+07	2026-11-05 16:45:00+07	2026-11-05 17:45:00+07	COMPANY	2	\N	\N	525000	0
9	HĐ-2026-0001-20261106-01	2026-11-06	REGULAR	COMPLETED	Nhà ăn tầng 1, Lô B3, KCX Tân Thuận, Phường Tân Thuận, Thành phố Hồ Chí Minh	2026-11-06 10:52:00+07	f	1	9	1	1	Nguyễn Minh	0909123456	Giao tại cổng số 2, gọi trước 10 phút.	2026-11-06 11:00:00+07	2026-11-06 10:15:00+07	2026-11-06 11:20:00+07	COMPANY	2	\N	\N	1825000	0
10	HĐ-2026-0001-20261106-02	2026-11-06	REGULAR	COMPLETED	Nhà ăn tầng 1, Lô B3, KCX Tân Thuận, Phường Tân Thuận, Thành phố Hồ Chí Minh	2026-11-06 17:20:00+07	f	1	10	1	2	Nguyễn Minh	0909123456	Giao tại cổng số 2, gọi trước 10 phút.	2026-11-06 17:30:00+07	2026-11-06 16:45:00+07	2026-11-06 17:45:00+07	COMPANY	2	\N	\N	525000	0
11	HĐ-2026-0001-20261109-01	2026-11-09	REGULAR	COMPLETED	Nhà ăn tầng 1, Lô B3, KCX Tân Thuận, Phường Tân Thuận, Thành phố Hồ Chí Minh	2026-11-09 10:52:00+07	f	1	11	2	1	Nguyễn Minh	0909123456	Giao tại cổng số 2, gọi trước 10 phút.	2026-11-09 11:00:00+07	2026-11-09 10:15:00+07	2026-11-09 11:20:00+07	COMPANY	2	\N	\N	1790000	0
12	HĐ-2026-0001-20261109-02	2026-11-09	REGULAR	COMPLETED	Nhà ăn tầng 1, Lô B3, KCX Tân Thuận, Phường Tân Thuận, Thành phố Hồ Chí Minh	2026-11-09 17:20:00+07	f	1	12	2	2	Nguyễn Minh	0909123456	Giao tại cổng số 2, gọi trước 10 phút.	2026-11-09 17:30:00+07	2026-11-09 16:45:00+07	2026-11-09 17:45:00+07	COMPANY	2	\N	\N	490000	0
13	HĐ-2026-0001-20261110-01	2026-11-10	REGULAR	COMPLETED	Nhà ăn tầng 1, Lô B3, KCX Tân Thuận, Phường Tân Thuận, Thành phố Hồ Chí Minh	2026-11-10 10:52:00+07	f	1	13	2	1	Nguyễn Minh	0909123456	Giao tại cổng số 2, gọi trước 10 phút.	2026-11-10 11:00:00+07	2026-11-10 10:15:00+07	2026-11-10 11:20:00+07	COMPANY	2	\N	\N	1715000	0
14	HĐ-2026-0001-20261110-02	2026-11-10	REGULAR	COMPLETED	Nhà ăn tầng 1, Lô B3, KCX Tân Thuận, Phường Tân Thuận, Thành phố Hồ Chí Minh	2026-11-10 17:20:00+07	f	1	14	2	2	Nguyễn Minh	0909123456	Giao tại cổng số 2, gọi trước 10 phút.	2026-11-10 17:30:00+07	2026-11-10 16:45:00+07	2026-11-10 17:45:00+07	COMPANY	2	\N	\N	490000	0
15	HĐ-2026-0001-20261111-01	2026-11-11	REGULAR	COMPLETED	Nhà ăn tầng 1, Lô B3, KCX Tân Thuận, Phường Tân Thuận, Thành phố Hồ Chí Minh	2026-11-11 10:52:00+07	f	1	15	2	1	Nguyễn Minh	0909123456	Giao tại cổng số 2, gọi trước 10 phút.	2026-11-11 11:00:00+07	2026-11-11 10:15:00+07	2026-11-11 11:20:00+07	COMPANY	2	\N	\N	1870000	0
16	HĐ-2026-0001-20261111-02	2026-11-11	REGULAR	COMPLETED	Nhà ăn tầng 1, Lô B3, KCX Tân Thuận, Phường Tân Thuận, Thành phố Hồ Chí Minh	2026-11-11 17:20:00+07	f	1	16	2	2	Nguyễn Minh	0909123456	Giao tại cổng số 2, gọi trước 10 phút.	2026-11-11 17:30:00+07	2026-11-11 16:45:00+07	2026-11-11 17:45:00+07	COMPANY	2	\N	\N	525000	0
17	HĐ-2026-0001-20261112-01	2026-11-12	REGULAR	COMPLETED	Nhà ăn tầng 1, Lô B3, KCX Tân Thuận, Phường Tân Thuận, Thành phố Hồ Chí Minh	2026-11-12 10:52:00+07	f	1	17	2	1	Nguyễn Minh	0909123456	Giao tại cổng số 2, gọi trước 10 phút.	2026-11-12 11:00:00+07	2026-11-12 10:15:00+07	2026-11-12 11:20:00+07	COMPANY	2	\N	\N	1715000	0
18	HĐ-2026-0001-20261112-02	2026-11-12	REGULAR	COMPLETED	Nhà ăn tầng 1, Lô B3, KCX Tân Thuận, Phường Tân Thuận, Thành phố Hồ Chí Minh	2026-11-12 17:20:00+07	f	1	18	2	2	Nguyễn Minh	0909123456	Giao tại cổng số 2, gọi trước 10 phút.	2026-11-12 17:30:00+07	2026-11-12 16:45:00+07	2026-11-12 17:45:00+07	COMPANY	2	\N	\N	525000	0
19	HĐ-2026-0001-20261113-01	2026-11-13	REGULAR	COMPLETED	Nhà ăn tầng 1, Lô B3, KCX Tân Thuận, Phường Tân Thuận, Thành phố Hồ Chí Minh	2026-11-13 10:52:00+07	f	1	19	2	1	Nguyễn Minh	0909123456	Giao tại cổng số 2, gọi trước 10 phút.	2026-11-13 11:00:00+07	2026-11-13 10:15:00+07	2026-11-13 11:20:00+07	COMPANY	2	\N	\N	1835000	0
20	HĐ-2026-0001-20261113-02	2026-11-13	REGULAR	COMPLETED	Nhà ăn tầng 1, Lô B3, KCX Tân Thuận, Phường Tân Thuận, Thành phố Hồ Chí Minh	2026-11-13 17:20:00+07	f	1	20	2	2	Nguyễn Minh	0909123456	Giao tại cổng số 2, gọi trước 10 phút.	2026-11-13 17:30:00+07	2026-11-13 16:45:00+07	2026-11-13 17:45:00+07	COMPANY	2	\N	\N	525000	0
21	HĐ-2026-0001-20261116-01	2026-11-16	REGULAR	COMPLETED	Nhà ăn tầng 1, Lô B3, KCX Tân Thuận, Phường Tân Thuận, Thành phố Hồ Chí Minh	2026-11-16 10:52:00+07	f	1	21	3	1	Nguyễn Minh	0909123456	Giao tại cổng số 2, gọi trước 10 phút.	2026-11-16 11:00:00+07	2026-11-16 10:15:00+07	2026-11-16 11:20:00+07	COMPANY	2	\N	\N	1825000	0
22	HĐ-2026-0001-20261116-02	2026-11-16	REGULAR	COMPLETED	Nhà ăn tầng 1, Lô B3, KCX Tân Thuận, Phường Tân Thuận, Thành phố Hồ Chí Minh	2026-11-16 17:20:00+07	f	1	22	3	2	Nguyễn Minh	0909123456	Giao tại cổng số 2, gọi trước 10 phút.	2026-11-16 17:30:00+07	2026-11-16 16:45:00+07	2026-11-16 17:45:00+07	COMPANY	2	\N	\N	490000	0
23	HĐ-2026-0001-20261117-01	2026-11-17	REGULAR	COMPLETED	Nhà ăn tầng 1, Lô B3, KCX Tân Thuận, Phường Tân Thuận, Thành phố Hồ Chí Minh	2026-11-17 10:52:00+07	f	1	23	3	1	Nguyễn Minh	0909123456	Giao tại cổng số 2, gọi trước 10 phút.	2026-11-17 11:00:00+07	2026-11-17 10:15:00+07	2026-11-17 11:20:00+07	COMPANY	2	\N	\N	1715000	0
24	HĐ-2026-0001-20261117-02	2026-11-17	REGULAR	COMPLETED	Nhà ăn tầng 1, Lô B3, KCX Tân Thuận, Phường Tân Thuận, Thành phố Hồ Chí Minh	2026-11-17 17:20:00+07	f	1	24	3	2	Nguyễn Minh	0909123456	Giao tại cổng số 2, gọi trước 10 phút.	2026-11-17 17:30:00+07	2026-11-17 16:45:00+07	2026-11-17 17:45:00+07	COMPANY	2	\N	\N	490000	0
25	HĐ-2026-0001-20261118-01	2026-11-18	REGULAR	COMPLETED	Nhà ăn tầng 1, Lô B3, KCX Tân Thuận, Phường Tân Thuận, Thành phố Hồ Chí Minh	2026-11-18 10:52:00+07	f	1	25	3	1	Nguyễn Minh	0909123456	Giao tại cổng số 2, gọi trước 10 phút.	2026-11-18 11:00:00+07	2026-11-18 10:15:00+07	2026-11-18 11:20:00+07	COMPANY	2	\N	\N	1870000	0
26	HĐ-2026-0001-20261118-02	2026-11-18	REGULAR	COMPLETED	Nhà ăn tầng 1, Lô B3, KCX Tân Thuận, Phường Tân Thuận, Thành phố Hồ Chí Minh	2026-11-18 17:20:00+07	f	1	26	3	2	Nguyễn Minh	0909123456	Giao tại cổng số 2, gọi trước 10 phút.	2026-11-18 17:30:00+07	2026-11-18 16:45:00+07	2026-11-18 17:45:00+07	COMPANY	2	\N	\N	525000	0
27	HĐ-2026-0001-20261119-01	2026-11-19	REGULAR	COMPLETED	Nhà ăn tầng 1, Lô B3, KCX Tân Thuận, Phường Tân Thuận, Thành phố Hồ Chí Minh	2026-11-19 10:52:00+07	f	1	27	3	1	Nguyễn Minh	0909123456	Giao tại cổng số 2, gọi trước 10 phút.	2026-11-19 11:00:00+07	2026-11-19 10:15:00+07	2026-11-19 11:20:00+07	COMPANY	2	\N	\N	1715000	0
28	HĐ-2026-0001-20261119-02	2026-11-19	REGULAR	COMPLETED	Nhà ăn tầng 1, Lô B3, KCX Tân Thuận, Phường Tân Thuận, Thành phố Hồ Chí Minh	2026-11-19 17:20:00+07	f	1	28	3	2	Nguyễn Minh	0909123456	Giao tại cổng số 2, gọi trước 10 phút.	2026-11-19 17:30:00+07	2026-11-19 16:45:00+07	2026-11-19 17:45:00+07	COMPANY	2	\N	\N	525000	0
29	HĐ-2026-0001-20261120-01	2026-11-20	REGULAR	COMPLETED	Nhà ăn tầng 1, Lô B3, KCX Tân Thuận, Phường Tân Thuận, Thành phố Hồ Chí Minh	2026-11-20 10:52:00+07	f	1	29	3	1	Nguyễn Minh	0909123456	Giao tại cổng số 2, gọi trước 10 phút.	2026-11-20 11:00:00+07	2026-11-20 10:15:00+07	2026-11-20 11:20:00+07	COMPANY	2	\N	\N	1790000	0
30	HĐ-2026-0001-20261120-02	2026-11-20	REGULAR	COMPLETED	Nhà ăn tầng 1, Lô B3, KCX Tân Thuận, Phường Tân Thuận, Thành phố Hồ Chí Minh	2026-11-20 17:20:00+07	f	1	30	3	2	Nguyễn Minh	0909123456	Giao tại cổng số 2, gọi trước 10 phút.	2026-11-20 17:30:00+07	2026-11-20 16:45:00+07	2026-11-20 17:45:00+07	COMPANY	2	\N	\N	490000	0
56	HĐ-2026-0003-20261123-01	2026-11-23	REGULAR	COMPLETED	Nhà ăn xưởng may số 2, 18 Đường số 7, KCN Tân Tạo	2026-11-23 11:17:00+07	f	13	77	\N	1	Lý Thanh Hải	0907000701	\N	2026-11-23 11:30:00+07	2026-11-23 10:45:00+07	2026-11-23 11:50:00+07	COMPANY	325	\N	\N	4864000	0
57	HĐ-2026-0003-20261124-01	2026-11-24	REGULAR	COMPLETED	Nhà ăn xưởng may số 2, 18 Đường số 7, KCN Tân Tạo	2026-11-24 11:17:00+07	f	13	78	\N	1	Lý Thanh Hải	0907000701	\N	2026-11-24 11:30:00+07	2026-11-24 10:45:00+07	2026-11-24 11:50:00+07	COMPANY	325	\N	\N	6400000	0
58	HĐ-2026-0003-20261125-01	2026-11-25	REGULAR	COMPLETED	Nhà ăn xưởng may số 2, 18 Đường số 7, KCN Tân Tạo	2026-11-25 11:17:00+07	f	13	79	\N	1	Lý Thanh Hải	0907000701	\N	2026-11-25 11:30:00+07	2026-11-25 10:45:00+07	2026-11-25 11:50:00+07	COMPANY	325	\N	\N	4864000	0
59	HĐ-2026-0003-20261126-01	2026-11-26	REGULAR	DELIVERED	Nhà ăn xưởng may số 2, 18 Đường số 7, KCN Tân Tạo	2026-11-26 11:17:00+07	f	13	80	\N	1	Lý Thanh Hải	0907000701	\N	2026-11-26 11:30:00+07	2026-11-26 10:45:00+07	\N	\N	\N	\N	\N	6272000	0
60	HĐ-2026-0003-20261127-01	2026-11-27	REGULAR	DELIVERING	Nhà ăn xưởng may số 2, 18 Đường số 7, KCN Tân Tạo	\N	f	13	81	\N	1	Lý Thanh Hải	0907000701	\N	2026-11-27 11:30:00+07	2026-11-27 10:45:00+07	\N	\N	\N	\N	\N	4864000	0
41	HĐ-2026-0003-20261102-01	2026-11-02	REGULAR	COMPLETED	Nhà ăn xưởng may số 2, 18 Đường số 7, KCN Tân Tạo	2026-11-02 11:17:00+07	f	13	62	4	1	Lý Thanh Hải	0907000701	\N	2026-11-02 11:30:00+07	2026-11-02 10:45:00+07	2026-11-02 11:50:00+07	COMPANY	325	\N	\N	4736000	0
42	HĐ-2026-0003-20261103-01	2026-11-03	REGULAR	COMPLETED	Nhà ăn xưởng may số 2, 18 Đường số 7, KCN Tân Tạo	2026-11-03 11:17:00+07	f	13	63	4	1	Lý Thanh Hải	0907000701	\N	2026-11-03 11:30:00+07	2026-11-03 10:45:00+07	2026-11-03 11:50:00+07	COMPANY	325	\N	\N	6272000	0
43	HĐ-2026-0003-20261104-01	2026-11-04	REGULAR	COMPLETED	Nhà ăn xưởng may số 2, 18 Đường số 7, KCN Tân Tạo	2026-11-04 11:17:00+07	f	13	64	4	1	Lý Thanh Hải	0907000701	\N	2026-11-04 11:30:00+07	2026-11-04 10:45:00+07	2026-11-04 11:50:00+07	COMPANY	325	\N	\N	4864000	0
44	HĐ-2026-0003-20261105-01	2026-11-05	REGULAR	COMPLETED	Nhà ăn xưởng may số 2, 18 Đường số 7, KCN Tân Tạo	2026-11-05 11:17:00+07	f	13	65	4	1	Lý Thanh Hải	0907000701	\N	2026-11-05 11:30:00+07	2026-11-05 10:45:00+07	2026-11-05 11:50:00+07	COMPANY	325	\N	\N	6400000	0
45	HĐ-2026-0003-20261106-01	2026-11-06	REGULAR	COMPLETED	Nhà ăn xưởng may số 2, 18 Đường số 7, KCN Tân Tạo	2026-11-06 11:17:00+07	f	13	66	4	1	Lý Thanh Hải	0907000701	\N	2026-11-06 11:30:00+07	2026-11-06 10:45:00+07	2026-11-06 11:50:00+07	COMPANY	325	\N	\N	4864000	0
46	HĐ-2026-0003-20261109-01	2026-11-09	REGULAR	COMPLETED	Nhà ăn xưởng may số 2, 18 Đường số 7, KCN Tân Tạo	2026-11-09 11:17:00+07	f	13	67	5	1	Lý Thanh Hải	0907000701	\N	2026-11-09 11:30:00+07	2026-11-09 10:45:00+07	2026-11-09 11:50:00+07	COMPANY	325	\N	\N	4736000	0
47	HĐ-2026-0003-20261110-01	2026-11-10	REGULAR	COMPLETED	Nhà ăn xưởng may số 2, 18 Đường số 7, KCN Tân Tạo	2026-11-10 11:17:00+07	f	13	68	5	1	Lý Thanh Hải	0907000701	\N	2026-11-10 11:30:00+07	2026-11-10 10:45:00+07	2026-11-10 11:50:00+07	COMPANY	325	\N	\N	6272000	0
48	HĐ-2026-0003-20261111-01	2026-11-11	REGULAR	COMPLETED	Nhà ăn xưởng may số 2, 18 Đường số 7, KCN Tân Tạo	2026-11-11 11:17:00+07	f	13	69	5	1	Lý Thanh Hải	0907000701	\N	2026-11-11 11:30:00+07	2026-11-11 10:45:00+07	2026-11-11 11:50:00+07	COMPANY	325	\N	\N	4864000	0
49	HĐ-2026-0003-20261112-01	2026-11-12	REGULAR	COMPLETED	Nhà ăn xưởng may số 2, 18 Đường số 7, KCN Tân Tạo	2026-11-12 11:17:00+07	f	13	70	5	1	Lý Thanh Hải	0907000701	\N	2026-11-12 11:30:00+07	2026-11-12 10:45:00+07	2026-11-12 11:50:00+07	COMPANY	325	\N	\N	6272000	0
50	HĐ-2026-0003-20261113-01	2026-11-13	REGULAR	COMPLETED	Nhà ăn xưởng may số 2, 18 Đường số 7, KCN Tân Tạo	2026-11-13 11:17:00+07	f	13	71	5	1	Lý Thanh Hải	0907000701	\N	2026-11-13 11:30:00+07	2026-11-13 10:45:00+07	2026-11-13 11:50:00+07	SUPPLIER	\N	\N	Doanh nghiệp không xác nhận sau 24 giờ, bếp hoàn thành theo số đã giao.	4736000	0
51	HĐ-2026-0003-20261116-01	2026-11-16	REGULAR	COMPLETED	Nhà ăn xưởng may số 2, 18 Đường số 7, KCN Tân Tạo	2026-11-16 11:17:00+07	f	13	72	6	1	Lý Thanh Hải	0907000701	\N	2026-11-16 11:30:00+07	2026-11-16 10:45:00+07	2026-11-16 11:50:00+07	COMPANY	325	\N	\N	4864000	0
52	HĐ-2026-0003-20261117-01	2026-11-17	REGULAR	COMPLETED	Nhà ăn xưởng may số 2, 18 Đường số 7, KCN Tân Tạo	2026-11-17 11:17:00+07	f	13	73	6	1	Lý Thanh Hải	0907000701	\N	2026-11-17 11:30:00+07	2026-11-17 10:45:00+07	2026-11-17 11:50:00+07	COMPANY	325	\N	\N	6272000	0
53	HĐ-2026-0003-20261118-01	2026-11-18	REGULAR	COMPLETED	Nhà ăn xưởng may số 2, 18 Đường số 7, KCN Tân Tạo	2026-11-18 11:17:00+07	f	13	74	6	1	Lý Thanh Hải	0907000701	\N	2026-11-18 11:30:00+07	2026-11-18 10:45:00+07	2026-11-18 11:50:00+07	COMPANY	325	Xe giao trễ 10 phút do kẹt xe.	\N	4768000	0
54	HĐ-2026-0003-20261119-01	2026-11-19	REGULAR	COMPLETED	Nhà ăn xưởng may số 2, 18 Đường số 7, KCN Tân Tạo	2026-11-19 11:17:00+07	f	13	75	6	1	Lý Thanh Hải	0907000701	\N	2026-11-19 11:30:00+07	2026-11-19 10:45:00+07	2026-11-19 11:50:00+07	COMPANY	325	\N	\N	6272000	0
55	HĐ-2026-0003-20261120-01	2026-11-20	REGULAR	COMPLETED	Nhà ăn xưởng may số 2, 18 Đường số 7, KCN Tân Tạo	2026-11-20 11:17:00+07	f	13	76	6	1	Lý Thanh Hải	0907000701	\N	2026-11-20 11:30:00+07	2026-11-20 10:45:00+07	2026-11-20 11:50:00+07	COMPANY	325	\N	\N	4736000	0
\.


--
-- Data for Name: price_list_version; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.price_list_version (id, version_no, proposed_effective_date, effective_date, note, adjustment_reason, reject_reason, status, partnership_id, version, created_at, sent_at, responded_at, confirmed_by_id, structure_changed, source_version_id) FROM stdin;
1	1	2026-11-02	2026-11-02	Bảng giá áp dụng từ tháng 11/2026.	\N	\N	ACTIVE	1	0	2026-10-27 08:30:00+07	2026-10-27 09:00:00+07	2026-10-28 14:00:00+07	2	f	\N
2	1	2026-12-07	\N	Bảng giá đề xuất cho Sao Việt.	\N	\N	PENDING	2	0	2026-11-24 09:00:00+07	2026-11-24 10:00:00+07	\N	\N	f	\N
21	1	2026-06-01	2026-06-01	Bảng giá suất trưa năm 2026.	\N	\N	SUPERSEDED	15	0	2026-05-15 09:00:00+07	2026-05-15 10:00:00+07	2026-05-18 14:00:00+07	325	f	\N
22	2	2026-09-01	2026-09-01	Bảng giá điều chỉnh từ tháng 9/2026.	Điều chỉnh theo giá nguyên liệu quý III/2026.	\N	ACTIVE	15	0	2026-08-10 09:00:00+07	2026-08-10 10:00:00+07	2026-08-14 14:00:00+07	325	f	21
23	3	2027-01-04	\N	Đề xuất giá năm 2027.	Giá thịt heo và gạo tăng khoảng 12%.	Mức tăng vượt ngân sách năm 2027, đề nghị giữ giá đến hết quý I/2027.	REJECTED	15	0	2026-11-20 09:00:00+07	2026-11-20 10:00:00+07	2026-11-22 15:00:00+07	\N	f	22
24	1	2026-12-14	2026-12-14	Bảng giá áp dụng từ khi mở bếp ăn.	\N	\N	CONFIRMED	16	0	2026-11-10 09:00:00+07	2026-11-10 10:00:00+07	2026-11-12 14:00:00+07	338	f	\N
25	1	2026-11-23	2026-11-23	Bảng giá suất trưa kho Quận 7.	\N	\N	ACTIVE	17	0	2026-11-16 09:00:00+07	2026-11-16 10:00:00+07	2026-11-18 14:00:00+07	345	f	\N
26	1	2026-12-07	\N	Bảng giá suất trưa xưởng cơ khí.	\N	\N	CANCELLED	18	0	2026-11-21 09:00:00+07	2026-11-21 10:00:00+07	\N	\N	f	\N
27	2	2026-12-14	\N	Bảng giá lập lại, đơn giá đã sửa.	Bản trước ghi nhầm đơn giá.	\N	DRAFT	18	0	2026-11-30 10:05:12.032419+07	\N	\N	\N	f	26
28	1	2026-08-03	2026-08-03	Bảng giá suất trưa nhà máy Phú Thịnh.	\N	\N	ACTIVE	19	0	2026-07-10 09:00:00+07	2026-07-10 10:00:00+07	2026-07-12 14:00:00+07	357	f	\N
29	1	2026-04-01	2026-04-01	Bảng giá suất trưa xưởng ép nhựa.	\N	\N	ACTIVE	20	0	2026-03-10 09:00:00+07	2026-03-10 10:00:00+07	2026-03-12 14:00:00+07	364	f	\N
\.


--
-- Data for Name: price_list_package; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.price_list_package (id, unit_price, price_list_version_id) FROM stdin;
1	35000	1
2	45000	1
3	33000	2
26	30000	21
27	32000	22
28	36000	23
29	34000	24
30	44000	24
31	33000	25
32	29000	26
33	31000	27
34	33000	28
35	43000	28
36	30000	29
\.


--
-- Data for Name: meal_package; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.meal_package (id, code, name, status, supplier_id, price_list_package_id, deleted_at) FROM stdin;
1	G00001	Suất thường	ACTIVE	1	\N	\N
2	G00002	Suất cao cấp	ACTIVE	1	\N	\N
3	G00001	Suất thường	ACTIVE	\N	1	\N
4	G00002	Suất cao cấp	ACTIVE	\N	2	\N
5	G00001	Suất thường	ACTIVE	\N	3	\N
6	G00001	Suất phổ thông	ACTIVE	2	\N	\N
7	G00002	Suất đặc biệt	ACTIVE	2	\N	\N
8	G00001	Suất phổ thông	ACTIVE	3	\N	\N
9	G00002	Suất đặc biệt	ACTIVE	3	\N	\N
10	G00001	Suất phổ thông	ACTIVE	4	\N	\N
11	G00002	Suất đặc biệt	ACTIVE	4	\N	\N
12	G00001	Suất phổ thông	ACTIVE	5	\N	\N
13	G00002	Suất đặc biệt	ACTIVE	5	\N	\N
14	G00001	Suất phổ thông	ACTIVE	6	\N	\N
15	G00002	Suất đặc biệt	ACTIVE	6	\N	\N
16	G00001	Suất phổ thông	ACTIVE	7	\N	\N
17	G00002	Suất đặc biệt	ACTIVE	7	\N	\N
18	G00001	Suất phổ thông	ACTIVE	8	\N	\N
19	G00002	Suất đặc biệt	ACTIVE	8	\N	\N
20	G00001	Suất phổ thông	ACTIVE	9	\N	\N
21	G00002	Suất đặc biệt	ACTIVE	9	\N	\N
22	G00001	Suất phổ thông	ACTIVE	10	\N	\N
23	G00002	Suất đặc biệt	ACTIVE	10	\N	\N
24	G00001	Suất phổ thông	ACTIVE	11	\N	\N
25	G00002	Suất đặc biệt	ACTIVE	11	\N	\N
26	G00001	Suất phổ thông	ACTIVE	12	\N	\N
27	G00002	Suất đặc biệt	ACTIVE	12	\N	\N
28	G00001	Suất phổ thông	ACTIVE	13	\N	\N
29	G00002	Suất đặc biệt	ACTIVE	13	\N	\N
52	G00001	Suất thường	ACTIVE	\N	26	\N
53	G00001	Suất thường	ACTIVE	\N	27	\N
54	G00001	Suất thường	ACTIVE	\N	28	\N
55	G00001	Suất thường	ACTIVE	\N	29	\N
56	G00002	Suất cao cấp	ACTIVE	\N	30	\N
57	G00001	Suất thường	ACTIVE	\N	31	\N
58	G00001	Suất thường	ACTIVE	\N	32	\N
59	G00001	Suất thường	ACTIVE	\N	33	\N
60	G00001	Suất thường	ACTIVE	\N	34	\N
61	G00002	Suất cao cấp	ACTIVE	\N	35	\N
62	G00001	Suất thường	ACTIVE	\N	36	\N
63	G00001	Suất phổ thông	ACTIVE	14	\N	\N
64	G00002	Suất đặc biệt	ACTIVE	14	\N	\N
\.


--
-- Data for Name: portion; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.portion (id, name, meal_package_id) FROM stdin;
1	Phần mặn	1
2	Phần chay	1
3	Phần mặn	2
4	Phần mặn	3
5	Phần chay	3
6	Phần mặn	4
7	Phần mặn	5
48	Phần mặn	52
49	Phần chay	52
50	Phần mặn	53
51	Phần chay	53
52	Phần mặn	54
53	Phần chay	54
54	Phần mặn	55
55	Phần chay	55
56	Phần mặn	56
57	Phần mặn	57
58	Phần chay	57
59	Phần mặn	58
60	Phần chay	58
61	Phần mặn	59
62	Phần chay	59
63	Phần mặn	60
64	Phần chay	60
65	Phần mặn	61
66	Phần mặn	62
67	Phần chay	62
\.


--
-- Data for Name: meal_registration; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.meal_registration (id, placed_at, status, employee_id, shift_day_id, serving_menu_id, portion_id, meal_order_id, service_date, meal_type_id, updated_at) FROM stdin;
1	2026-11-01 14:12:00+07	LOCKED	2	1	1	4	1	2026-11-02	2	\N
2	2026-11-01 14:19:00+07	LOCKED	3	1	1	4	1	2026-11-02	2	\N
3	2026-11-01 14:26:00+07	LOCKED	4	1	2	6	1	2026-11-02	2	\N
4	2026-11-01 14:33:00+07	LOCKED	5	1	1	4	1	2026-11-02	2	\N
5	2026-11-01 14:40:00+07	LOCKED	6	1	1	4	1	2026-11-02	2	\N
6	2026-11-01 14:54:00+07	LOCKED	8	1	1	4	1	2026-11-02	2	\N
7	2026-11-01 15:01:00+07	LOCKED	9	1	1	5	1	2026-11-02	2	\N
8	2026-11-01 15:15:00+07	LOCKED	11	1	2	6	1	2026-11-02	2	\N
9	2026-11-01 15:22:00+07	LOCKED	12	1	1	4	1	2026-11-02	2	\N
10	2026-11-01 15:29:00+07	LOCKED	13	1	1	4	1	2026-11-02	2	\N
11	2026-11-01 15:36:00+07	LOCKED	14	1	2	6	1	2026-11-02	2	\N
12	2026-11-01 15:43:00+07	LOCKED	15	1	1	4	1	2026-11-02	2	\N
13	2026-11-01 15:50:00+07	LOCKED	16	1	1	4	1	2026-11-02	2	\N
14	2026-11-01 15:57:00+07	LOCKED	17	1	2	6	1	2026-11-02	2	\N
15	2026-11-01 16:04:00+07	LOCKED	18	1	1	4	1	2026-11-02	2	\N
16	2026-11-01 16:11:00+07	LOCKED	19	1	1	5	1	2026-11-02	2	\N
17	2026-11-01 16:25:00+07	LOCKED	21	1	1	4	1	2026-11-02	2	\N
18	2026-11-01 16:32:00+07	LOCKED	22	1	1	4	1	2026-11-02	2	\N
19	2026-11-01 16:46:00+07	LOCKED	24	1	1	5	1	2026-11-02	2	\N
20	2026-11-01 16:53:00+07	LOCKED	25	1	1	4	1	2026-11-02	2	\N
21	2026-11-01 17:00:00+07	LOCKED	26	1	1	4	1	2026-11-02	2	\N
22	2026-11-01 17:07:00+07	LOCKED	27	1	2	6	1	2026-11-02	2	\N
23	2026-11-01 17:14:00+07	LOCKED	28	1	1	4	1	2026-11-02	2	\N
24	2026-11-01 17:21:00+07	LOCKED	29	1	1	5	1	2026-11-02	2	\N
25	2026-11-01 17:28:00+07	LOCKED	30	1	2	6	1	2026-11-02	2	\N
26	2026-11-01 17:35:00+07	LOCKED	31	1	1	4	1	2026-11-02	2	\N
27	2026-11-01 17:42:00+07	LOCKED	32	1	1	4	1	2026-11-02	2	\N
28	2026-11-01 17:56:00+07	LOCKED	34	1	1	5	1	2026-11-02	2	\N
29	2026-11-01 18:03:00+07	LOCKED	35	1	1	4	1	2026-11-02	2	\N
30	2026-11-01 18:17:00+07	LOCKED	37	1	1	4	1	2026-11-02	2	\N
31	2026-11-01 18:24:00+07	LOCKED	38	1	1	4	1	2026-11-02	2	\N
32	2026-11-01 18:38:00+07	LOCKED	40	1	2	6	1	2026-11-02	2	\N
33	2026-11-01 18:45:00+07	LOCKED	41	1	1	4	1	2026-11-02	2	\N
34	2026-11-01 18:52:00+07	LOCKED	42	1	1	4	1	2026-11-02	2	\N
35	2026-11-01 18:59:00+07	LOCKED	43	1	2	6	1	2026-11-02	2	\N
36	2026-11-01 19:06:00+07	LOCKED	44	1	1	5	1	2026-11-02	2	\N
37	2026-11-01 19:13:00+07	LOCKED	45	1	1	4	1	2026-11-02	2	\N
38	2026-11-01 19:20:00+07	LOCKED	46	1	2	6	1	2026-11-02	2	\N
39	2026-11-01 19:27:00+07	LOCKED	47	1	1	4	1	2026-11-02	2	\N
40	2026-11-01 19:34:00+07	LOCKED	48	1	1	4	1	2026-11-02	2	\N
41	2026-11-01 19:48:00+07	LOCKED	50	1	1	4	1	2026-11-02	2	\N
42	2026-11-01 19:55:00+07	LOCKED	51	1	1	4	1	2026-11-02	2	\N
43	2026-11-01 20:09:00+07	LOCKED	53	1	2	6	1	2026-11-02	2	\N
44	2026-11-01 20:16:00+07	LOCKED	54	1	1	5	1	2026-11-02	2	\N
45	2026-11-01 20:23:00+07	LOCKED	55	1	1	4	1	2026-11-02	2	\N
46	2026-11-01 20:30:00+07	LOCKED	56	1	2	6	1	2026-11-02	2	\N
47	2026-11-01 20:37:00+07	LOCKED	57	1	1	4	1	2026-11-02	2	\N
48	2026-11-01 20:44:00+07	LOCKED	58	1	1	4	1	2026-11-02	2	\N
49	2026-11-01 20:51:00+07	LOCKED	59	1	2	6	1	2026-11-02	2	\N
50	2026-11-01 14:26:00+07	LOCKED	4	2	3	4	2	2026-11-02	3	\N
51	2026-11-01 14:47:00+07	LOCKED	7	2	3	5	2	2026-11-02	3	\N
52	2026-11-01 15:15:00+07	LOCKED	11	2	3	4	2	2026-11-02	3	\N
53	2026-11-01 15:36:00+07	LOCKED	14	2	3	4	2	2026-11-02	3	\N
54	2026-11-01 15:57:00+07	LOCKED	17	2	3	5	2	2026-11-02	3	\N
55	2026-11-01 16:18:00+07	LOCKED	20	2	3	4	2	2026-11-02	3	\N
56	2026-11-01 17:07:00+07	LOCKED	27	2	3	5	2	2026-11-02	3	\N
57	2026-11-01 17:28:00+07	LOCKED	30	2	3	4	2	2026-11-02	3	\N
58	2026-11-01 17:49:00+07	LOCKED	33	2	3	4	2	2026-11-02	3	\N
59	2026-11-01 18:38:00+07	LOCKED	40	2	3	4	2	2026-11-02	3	\N
60	2026-11-01 18:59:00+07	LOCKED	43	2	3	4	2	2026-11-02	3	\N
61	2026-11-01 19:20:00+07	LOCKED	46	2	3	4	2	2026-11-02	3	\N
62	2026-11-01 19:41:00+07	LOCKED	49	2	3	4	2	2026-11-02	3	\N
63	2026-11-01 20:30:00+07	LOCKED	56	2	3	4	2	2026-11-02	3	\N
64	2026-11-01 20:51:00+07	LOCKED	59	2	3	4	2	2026-11-02	3	\N
65	2026-11-02 14:12:00+07	LOCKED	2	3	1	4	3	2026-11-03	2	\N
66	2026-11-02 14:19:00+07	LOCKED	3	3	1	4	3	2026-11-03	2	\N
67	2026-11-02 14:26:00+07	LOCKED	4	3	1	4	3	2026-11-03	2	\N
68	2026-11-02 14:33:00+07	LOCKED	5	3	1	4	3	2026-11-03	2	\N
69	2026-11-02 14:40:00+07	LOCKED	6	3	1	5	3	2026-11-03	2	\N
70	2026-11-02 14:47:00+07	LOCKED	7	3	1	4	3	2026-11-03	2	\N
71	2026-11-02 14:54:00+07	LOCKED	8	3	1	4	3	2026-11-03	2	\N
72	2026-11-02 15:01:00+07	LOCKED	9	3	1	4	3	2026-11-03	2	\N
73	2026-11-02 15:15:00+07	LOCKED	11	3	1	5	3	2026-11-03	2	\N
74	2026-11-02 15:22:00+07	LOCKED	12	3	1	4	3	2026-11-03	2	\N
75	2026-11-02 15:36:00+07	LOCKED	14	3	1	4	3	2026-11-03	2	\N
76	2026-11-02 15:43:00+07	LOCKED	15	3	1	4	3	2026-11-03	2	\N
77	2026-11-02 15:57:00+07	LOCKED	17	3	1	4	3	2026-11-03	2	\N
78	2026-11-02 16:04:00+07	LOCKED	18	3	1	4	3	2026-11-03	2	\N
79	2026-11-02 16:11:00+07	LOCKED	19	3	1	4	3	2026-11-03	2	\N
80	2026-11-02 16:18:00+07	LOCKED	20	3	1	4	3	2026-11-03	2	\N
81	2026-11-02 16:25:00+07	LOCKED	21	3	1	5	3	2026-11-03	2	\N
82	2026-11-02 16:32:00+07	LOCKED	22	3	1	4	3	2026-11-03	2	\N
83	2026-11-02 16:39:00+07	LOCKED	23	3	1	4	3	2026-11-03	2	\N
84	2026-11-02 16:46:00+07	LOCKED	24	3	1	4	3	2026-11-03	2	\N
85	2026-11-02 16:53:00+07	LOCKED	25	3	1	4	3	2026-11-03	2	\N
86	2026-11-02 17:07:00+07	LOCKED	27	3	1	4	3	2026-11-03	2	\N
87	2026-11-02 17:14:00+07	LOCKED	28	3	1	4	3	2026-11-03	2	\N
88	2026-11-02 17:28:00+07	LOCKED	30	3	1	4	3	2026-11-03	2	\N
89	2026-11-02 17:35:00+07	LOCKED	31	3	1	5	3	2026-11-03	2	\N
90	2026-11-02 17:42:00+07	LOCKED	32	3	1	4	3	2026-11-03	2	\N
91	2026-11-02 17:49:00+07	LOCKED	33	3	1	4	3	2026-11-03	2	\N
92	2026-11-02 17:56:00+07	LOCKED	34	3	1	4	3	2026-11-03	2	\N
93	2026-11-02 18:03:00+07	LOCKED	35	3	1	4	3	2026-11-03	2	\N
94	2026-11-02 18:10:00+07	LOCKED	36	3	1	5	3	2026-11-03	2	\N
95	2026-11-02 18:17:00+07	LOCKED	37	3	1	4	3	2026-11-03	2	\N
96	2026-11-02 18:24:00+07	LOCKED	38	3	1	4	3	2026-11-03	2	\N
97	2026-11-02 18:38:00+07	LOCKED	40	3	1	4	3	2026-11-03	2	\N
98	2026-11-02 18:45:00+07	LOCKED	41	3	1	5	3	2026-11-03	2	\N
99	2026-11-02 18:59:00+07	LOCKED	43	3	1	4	3	2026-11-03	2	\N
100	2026-11-02 19:06:00+07	LOCKED	44	3	1	4	3	2026-11-03	2	\N
101	2026-11-02 19:13:00+07	LOCKED	45	3	1	4	3	2026-11-03	2	\N
102	2026-11-02 19:20:00+07	LOCKED	46	3	1	5	3	2026-11-03	2	\N
103	2026-11-02 19:27:00+07	LOCKED	47	3	1	4	3	2026-11-03	2	\N
104	2026-11-02 19:34:00+07	LOCKED	48	3	1	4	3	2026-11-03	2	\N
105	2026-11-02 19:41:00+07	LOCKED	49	3	1	4	3	2026-11-03	2	\N
106	2026-11-02 19:48:00+07	LOCKED	50	3	1	4	3	2026-11-03	2	\N
107	2026-11-02 19:55:00+07	LOCKED	51	3	1	5	3	2026-11-03	2	\N
108	2026-11-02 20:02:00+07	LOCKED	52	3	1	4	3	2026-11-03	2	\N
109	2026-11-02 20:09:00+07	LOCKED	53	3	1	4	3	2026-11-03	2	\N
110	2026-11-02 20:16:00+07	LOCKED	54	3	1	4	3	2026-11-03	2	\N
111	2026-11-02 20:30:00+07	LOCKED	56	3	1	5	3	2026-11-03	2	\N
112	2026-11-02 20:37:00+07	LOCKED	57	3	1	4	3	2026-11-03	2	\N
113	2026-11-02 20:51:00+07	LOCKED	59	3	1	4	3	2026-11-03	2	\N
114	2026-11-02 14:26:00+07	LOCKED	4	4	3	5	4	2026-11-03	3	\N
115	2026-11-02 14:47:00+07	LOCKED	7	4	3	4	4	2026-11-03	3	\N
116	2026-11-02 15:08:00+07	LOCKED	10	4	3	4	4	2026-11-03	3	\N
117	2026-11-02 15:57:00+07	LOCKED	17	4	3	4	4	2026-11-03	3	\N
118	2026-11-02 16:18:00+07	LOCKED	20	4	3	4	4	2026-11-03	3	\N
119	2026-11-02 16:39:00+07	LOCKED	23	4	3	4	4	2026-11-03	3	\N
120	2026-11-02 17:00:00+07	LOCKED	26	4	3	4	4	2026-11-03	3	\N
121	2026-11-02 17:49:00+07	LOCKED	33	4	3	4	4	2026-11-03	3	\N
122	2026-11-02 18:10:00+07	LOCKED	36	4	3	4	4	2026-11-03	3	\N
123	2026-11-02 18:31:00+07	LOCKED	39	4	3	5	4	2026-11-03	3	\N
124	2026-11-02 19:20:00+07	LOCKED	46	4	3	4	4	2026-11-03	3	\N
125	2026-11-02 19:41:00+07	LOCKED	49	4	3	5	4	2026-11-03	3	\N
126	2026-11-02 20:02:00+07	LOCKED	52	4	3	4	4	2026-11-03	3	\N
127	2026-11-02 20:23:00+07	LOCKED	55	4	3	4	4	2026-11-03	3	\N
128	2026-11-03 14:12:00+07	LOCKED	2	5	1	4	5	2026-11-04	2	\N
129	2026-11-03 14:26:00+07	LOCKED	4	5	1	4	5	2026-11-04	2	\N
130	2026-11-03 14:33:00+07	LOCKED	5	5	1	4	5	2026-11-04	2	\N
131	2026-11-03 14:47:00+07	LOCKED	7	5	2	6	5	2026-11-04	2	\N
132	2026-11-03 14:54:00+07	LOCKED	8	5	1	5	5	2026-11-04	2	\N
133	2026-11-03 15:01:00+07	LOCKED	9	5	1	4	5	2026-11-04	2	\N
134	2026-11-03 15:08:00+07	LOCKED	10	5	2	6	5	2026-11-04	2	\N
135	2026-11-03 15:15:00+07	LOCKED	11	5	1	4	5	2026-11-04	2	\N
136	2026-11-03 15:22:00+07	LOCKED	12	5	1	4	5	2026-11-04	2	\N
137	2026-11-03 15:29:00+07	LOCKED	13	5	2	6	5	2026-11-04	2	\N
138	2026-11-03 15:36:00+07	LOCKED	14	5	1	4	5	2026-11-04	2	\N
139	2026-11-03 15:43:00+07	LOCKED	15	5	1	4	5	2026-11-04	2	\N
140	2026-11-03 15:57:00+07	LOCKED	17	5	1	4	5	2026-11-04	2	\N
141	2026-11-03 16:04:00+07	LOCKED	18	5	1	5	5	2026-11-04	2	\N
142	2026-11-03 16:18:00+07	LOCKED	20	5	1	4	5	2026-11-04	2	\N
143	2026-11-03 16:25:00+07	LOCKED	21	5	1	4	5	2026-11-04	2	\N
144	2026-11-03 16:32:00+07	LOCKED	22	5	1	4	5	2026-11-04	2	\N
145	2026-11-03 16:39:00+07	LOCKED	23	5	2	6	5	2026-11-04	2	\N
146	2026-11-03 16:46:00+07	LOCKED	24	5	1	4	5	2026-11-04	2	\N
147	2026-11-03 16:53:00+07	LOCKED	25	5	1	4	5	2026-11-04	2	\N
148	2026-11-03 17:00:00+07	LOCKED	26	5	2	6	5	2026-11-04	2	\N
149	2026-11-03 17:07:00+07	LOCKED	27	5	1	4	5	2026-11-04	2	\N
150	2026-11-03 17:14:00+07	LOCKED	28	5	1	5	5	2026-11-04	2	\N
151	2026-11-03 17:21:00+07	LOCKED	29	5	2	6	5	2026-11-04	2	\N
152	2026-11-03 17:28:00+07	LOCKED	30	5	1	4	5	2026-11-04	2	\N
153	2026-11-03 17:35:00+07	LOCKED	31	5	1	4	5	2026-11-04	2	\N
154	2026-11-03 17:49:00+07	LOCKED	33	5	1	5	5	2026-11-04	2	\N
155	2026-11-03 17:56:00+07	LOCKED	34	5	1	4	5	2026-11-04	2	\N
156	2026-11-03 18:10:00+07	LOCKED	36	5	2	6	5	2026-11-04	2	\N
157	2026-11-03 18:17:00+07	LOCKED	37	5	1	4	5	2026-11-04	2	\N
158	2026-11-03 18:24:00+07	LOCKED	38	5	1	5	5	2026-11-04	2	\N
159	2026-11-03 18:31:00+07	LOCKED	39	5	2	6	5	2026-11-04	2	\N
160	2026-11-03 18:38:00+07	LOCKED	40	5	1	4	5	2026-11-04	2	\N
161	2026-11-03 18:45:00+07	LOCKED	41	5	1	4	5	2026-11-04	2	\N
162	2026-11-03 18:52:00+07	LOCKED	42	5	2	6	5	2026-11-04	2	\N
163	2026-11-03 18:59:00+07	LOCKED	43	5	1	5	5	2026-11-04	2	\N
164	2026-11-03 19:06:00+07	LOCKED	44	5	1	4	5	2026-11-04	2	\N
165	2026-11-03 19:20:00+07	LOCKED	46	5	1	4	5	2026-11-04	2	\N
166	2026-11-03 19:27:00+07	LOCKED	47	5	1	4	5	2026-11-04	2	\N
167	2026-11-03 19:41:00+07	LOCKED	49	5	1	4	5	2026-11-04	2	\N
168	2026-11-03 19:48:00+07	LOCKED	50	5	1	4	5	2026-11-04	2	\N
169	2026-11-03 19:55:00+07	LOCKED	51	5	1	4	5	2026-11-04	2	\N
170	2026-11-03 20:02:00+07	LOCKED	52	5	2	6	5	2026-11-04	2	\N
171	2026-11-03 20:09:00+07	LOCKED	53	5	1	5	5	2026-11-04	2	\N
172	2026-11-03 20:16:00+07	LOCKED	54	5	1	4	5	2026-11-04	2	\N
173	2026-11-03 20:23:00+07	LOCKED	55	5	2	6	5	2026-11-04	2	\N
174	2026-11-03 20:30:00+07	LOCKED	56	5	1	4	5	2026-11-04	2	\N
175	2026-11-03 20:37:00+07	LOCKED	57	5	1	4	5	2026-11-04	2	\N
176	2026-11-03 20:44:00+07	LOCKED	58	5	2	6	5	2026-11-04	2	\N
177	2026-11-03 20:51:00+07	LOCKED	59	5	1	4	5	2026-11-04	2	\N
178	2026-11-03 14:19:00+07	LOCKED	3	6	3	4	6	2026-11-04	3	\N
179	2026-11-03 15:08:00+07	LOCKED	10	6	3	4	6	2026-11-04	3	\N
180	2026-11-03 15:29:00+07	LOCKED	13	6	3	4	6	2026-11-04	3	\N
181	2026-11-03 15:50:00+07	LOCKED	16	6	3	5	6	2026-11-04	3	\N
182	2026-11-03 16:39:00+07	LOCKED	23	6	3	4	6	2026-11-04	3	\N
183	2026-11-03 17:00:00+07	LOCKED	26	6	3	5	6	2026-11-04	3	\N
184	2026-11-03 17:21:00+07	LOCKED	29	6	3	4	6	2026-11-04	3	\N
185	2026-11-03 17:42:00+07	LOCKED	32	6	3	4	6	2026-11-04	3	\N
186	2026-11-03 18:31:00+07	LOCKED	39	6	3	4	6	2026-11-04	3	\N
187	2026-11-03 18:52:00+07	LOCKED	42	6	3	4	6	2026-11-04	3	\N
188	2026-11-03 19:13:00+07	LOCKED	45	6	3	4	6	2026-11-04	3	\N
189	2026-11-03 20:02:00+07	LOCKED	52	6	3	4	6	2026-11-04	3	\N
190	2026-11-03 20:23:00+07	LOCKED	55	6	3	4	6	2026-11-04	3	\N
191	2026-11-03 20:44:00+07	LOCKED	58	6	3	4	6	2026-11-04	3	\N
192	2026-11-04 14:12:00+07	LOCKED	2	7	1	4	7	2026-11-05	2	\N
193	2026-11-04 14:19:00+07	LOCKED	3	7	1	4	7	2026-11-05	2	\N
194	2026-11-04 14:26:00+07	LOCKED	4	7	1	4	7	2026-11-05	2	\N
195	2026-11-04 14:33:00+07	LOCKED	5	7	1	5	7	2026-11-05	2	\N
196	2026-11-04 14:40:00+07	LOCKED	6	7	1	4	7	2026-11-05	2	\N
197	2026-11-04 14:47:00+07	LOCKED	7	7	1	4	7	2026-11-05	2	\N
198	2026-11-04 14:54:00+07	LOCKED	8	7	1	4	7	2026-11-05	2	\N
199	2026-11-04 15:08:00+07	LOCKED	10	7	1	5	7	2026-11-05	2	\N
200	2026-11-04 15:15:00+07	LOCKED	11	7	1	4	7	2026-11-05	2	\N
201	2026-11-04 15:29:00+07	LOCKED	13	7	1	4	7	2026-11-05	2	\N
202	2026-11-04 15:36:00+07	LOCKED	14	7	1	4	7	2026-11-05	2	\N
203	2026-11-04 15:43:00+07	LOCKED	15	7	1	5	7	2026-11-05	2	\N
204	2026-11-04 15:50:00+07	LOCKED	16	7	1	4	7	2026-11-05	2	\N
205	2026-11-04 15:57:00+07	LOCKED	17	7	1	4	7	2026-11-05	2	\N
206	2026-11-04 16:04:00+07	LOCKED	18	7	1	4	7	2026-11-05	2	\N
207	2026-11-04 16:11:00+07	LOCKED	19	7	1	4	7	2026-11-05	2	\N
208	2026-11-04 16:18:00+07	LOCKED	20	7	1	5	7	2026-11-05	2	\N
209	2026-11-04 16:25:00+07	LOCKED	21	7	1	4	7	2026-11-05	2	\N
210	2026-11-04 16:39:00+07	LOCKED	23	7	1	4	7	2026-11-05	2	\N
211	2026-11-04 16:46:00+07	LOCKED	24	7	1	4	7	2026-11-05	2	\N
212	2026-11-04 17:00:00+07	LOCKED	26	7	1	4	7	2026-11-05	2	\N
213	2026-11-04 17:07:00+07	LOCKED	27	7	1	4	7	2026-11-05	2	\N
214	2026-11-04 17:14:00+07	LOCKED	28	7	1	4	7	2026-11-05	2	\N
215	2026-11-04 17:21:00+07	LOCKED	29	7	1	4	7	2026-11-05	2	\N
216	2026-11-04 17:28:00+07	LOCKED	30	7	1	5	7	2026-11-05	2	\N
217	2026-11-04 17:35:00+07	LOCKED	31	7	1	4	7	2026-11-05	2	\N
218	2026-11-04 17:42:00+07	LOCKED	32	7	1	4	7	2026-11-05	2	\N
219	2026-11-04 17:49:00+07	LOCKED	33	7	1	4	7	2026-11-05	2	\N
220	2026-11-04 17:56:00+07	LOCKED	34	7	1	4	7	2026-11-05	2	\N
221	2026-11-04 18:03:00+07	LOCKED	35	7	1	5	7	2026-11-05	2	\N
222	2026-11-04 18:10:00+07	LOCKED	36	7	1	4	7	2026-11-05	2	\N
223	2026-11-04 18:17:00+07	LOCKED	37	7	1	4	7	2026-11-05	2	\N
224	2026-11-04 18:31:00+07	LOCKED	39	7	1	4	7	2026-11-05	2	\N
225	2026-11-04 18:38:00+07	LOCKED	40	7	1	5	7	2026-11-05	2	\N
226	2026-11-04 18:52:00+07	LOCKED	42	7	1	4	7	2026-11-05	2	\N
227	2026-11-04 18:59:00+07	LOCKED	43	7	1	4	7	2026-11-05	2	\N
228	2026-11-04 19:06:00+07	LOCKED	44	7	1	4	7	2026-11-05	2	\N
229	2026-11-04 19:13:00+07	LOCKED	45	7	1	5	7	2026-11-05	2	\N
230	2026-11-04 19:20:00+07	LOCKED	46	7	1	4	7	2026-11-05	2	\N
231	2026-11-04 19:27:00+07	LOCKED	47	7	1	4	7	2026-11-05	2	\N
232	2026-11-04 19:34:00+07	LOCKED	48	7	1	4	7	2026-11-05	2	\N
233	2026-11-04 19:41:00+07	LOCKED	49	7	1	4	7	2026-11-05	2	\N
234	2026-11-04 19:48:00+07	LOCKED	50	7	1	5	7	2026-11-05	2	\N
235	2026-11-04 20:02:00+07	LOCKED	52	7	1	4	7	2026-11-05	2	\N
236	2026-11-04 20:09:00+07	LOCKED	53	7	1	4	7	2026-11-05	2	\N
237	2026-11-04 20:23:00+07	LOCKED	55	7	1	5	7	2026-11-05	2	\N
238	2026-11-04 20:30:00+07	LOCKED	56	7	1	4	7	2026-11-05	2	\N
239	2026-11-04 20:37:00+07	LOCKED	57	7	1	4	7	2026-11-05	2	\N
240	2026-11-04 20:44:00+07	LOCKED	58	7	1	4	7	2026-11-05	2	\N
241	2026-11-04 20:51:00+07	LOCKED	59	7	1	4	7	2026-11-05	2	\N
242	2026-11-04 14:19:00+07	LOCKED	3	8	3	5	8	2026-11-05	3	\N
243	2026-11-04 14:40:00+07	LOCKED	6	8	3	4	8	2026-11-05	3	\N
244	2026-11-04 15:01:00+07	LOCKED	9	8	3	4	8	2026-11-05	3	\N
245	2026-11-04 15:50:00+07	LOCKED	16	8	3	4	8	2026-11-05	3	\N
246	2026-11-04 16:11:00+07	LOCKED	19	8	3	4	8	2026-11-05	3	\N
247	2026-11-04 16:32:00+07	LOCKED	22	8	3	4	8	2026-11-05	3	\N
248	2026-11-04 17:21:00+07	LOCKED	29	8	3	4	8	2026-11-05	3	\N
249	2026-11-04 17:42:00+07	LOCKED	32	8	3	4	8	2026-11-05	3	\N
250	2026-11-04 18:03:00+07	LOCKED	35	8	3	4	8	2026-11-05	3	\N
251	2026-11-04 18:24:00+07	LOCKED	38	8	3	5	8	2026-11-05	3	\N
252	2026-11-04 18:52:00+07	LOCKED	42	8	3	4	8	2026-11-05	3	\N
253	2026-11-04 19:13:00+07	LOCKED	45	8	3	4	8	2026-11-05	3	\N
254	2026-11-04 19:34:00+07	LOCKED	48	8	3	5	8	2026-11-05	3	\N
255	2026-11-04 19:55:00+07	LOCKED	51	8	3	4	8	2026-11-05	3	\N
256	2026-11-04 20:44:00+07	LOCKED	58	8	3	5	8	2026-11-05	3	\N
257	2026-11-05 14:19:00+07	LOCKED	3	9	1	4	9	2026-11-06	2	\N
258	2026-11-05 14:26:00+07	LOCKED	4	9	1	4	9	2026-11-06	2	\N
259	2026-11-05 14:33:00+07	LOCKED	5	9	1	4	9	2026-11-06	2	\N
260	2026-11-05 14:40:00+07	LOCKED	6	9	2	6	9	2026-11-06	2	\N
261	2026-11-05 14:47:00+07	LOCKED	7	9	1	5	9	2026-11-06	2	\N
262	2026-11-05 14:54:00+07	LOCKED	8	9	1	4	9	2026-11-06	2	\N
263	2026-11-05 15:01:00+07	LOCKED	9	9	2	6	9	2026-11-06	2	\N
264	2026-11-05 15:08:00+07	LOCKED	10	9	1	4	9	2026-11-06	2	\N
265	2026-11-05 15:15:00+07	LOCKED	11	9	1	4	9	2026-11-06	2	\N
266	2026-11-05 15:22:00+07	LOCKED	12	9	2	6	9	2026-11-06	2	\N
267	2026-11-05 15:29:00+07	LOCKED	13	9	1	4	9	2026-11-06	2	\N
268	2026-11-05 15:36:00+07	LOCKED	14	9	1	4	9	2026-11-06	2	\N
269	2026-11-05 15:50:00+07	LOCKED	16	9	1	4	9	2026-11-06	2	\N
270	2026-11-05 15:57:00+07	LOCKED	17	9	1	5	9	2026-11-06	2	\N
271	2026-11-05 16:11:00+07	LOCKED	19	9	2	6	9	2026-11-06	2	\N
272	2026-11-05 16:18:00+07	LOCKED	20	9	1	4	9	2026-11-06	2	\N
273	2026-11-05 16:25:00+07	LOCKED	21	9	1	4	9	2026-11-06	2	\N
274	2026-11-05 16:32:00+07	LOCKED	22	9	2	6	9	2026-11-06	2	\N
275	2026-11-05 16:39:00+07	LOCKED	23	9	1	4	9	2026-11-06	2	\N
276	2026-11-05 16:46:00+07	LOCKED	24	9	1	4	9	2026-11-06	2	\N
277	2026-11-05 16:53:00+07	LOCKED	25	9	2	6	9	2026-11-06	2	\N
278	2026-11-05 17:00:00+07	LOCKED	26	9	1	4	9	2026-11-06	2	\N
279	2026-11-05 17:07:00+07	LOCKED	27	9	1	5	9	2026-11-06	2	\N
280	2026-11-05 17:21:00+07	LOCKED	29	9	1	4	9	2026-11-06	2	\N
281	2026-11-05 17:28:00+07	LOCKED	30	9	1	4	9	2026-11-06	2	\N
282	2026-11-05 17:42:00+07	LOCKED	32	9	1	5	9	2026-11-06	2	\N
283	2026-11-05 17:49:00+07	LOCKED	33	9	1	4	9	2026-11-06	2	\N
284	2026-11-05 17:56:00+07	LOCKED	34	9	1	4	9	2026-11-06	2	\N
285	2026-11-05 18:03:00+07	LOCKED	35	9	2	6	9	2026-11-06	2	\N
286	2026-11-05 18:10:00+07	LOCKED	36	9	1	4	9	2026-11-06	2	\N
287	2026-11-05 18:17:00+07	LOCKED	37	9	1	5	9	2026-11-06	2	\N
288	2026-11-05 18:24:00+07	LOCKED	38	9	2	6	9	2026-11-06	2	\N
289	2026-11-05 18:31:00+07	LOCKED	39	9	1	4	9	2026-11-06	2	\N
290	2026-11-05 18:38:00+07	LOCKED	40	9	1	4	9	2026-11-06	2	\N
291	2026-11-05 18:52:00+07	LOCKED	42	9	1	5	9	2026-11-06	2	\N
292	2026-11-05 18:59:00+07	LOCKED	43	9	1	4	9	2026-11-06	2	\N
293	2026-11-05 19:13:00+07	LOCKED	45	9	1	4	9	2026-11-06	2	\N
294	2026-11-05 19:20:00+07	LOCKED	46	9	1	4	9	2026-11-06	2	\N
295	2026-11-05 19:34:00+07	LOCKED	48	9	2	6	9	2026-11-06	2	\N
296	2026-11-05 19:41:00+07	LOCKED	49	9	1	4	9	2026-11-06	2	\N
297	2026-11-05 19:48:00+07	LOCKED	50	9	1	4	9	2026-11-06	2	\N
298	2026-11-05 19:55:00+07	LOCKED	51	9	2	6	9	2026-11-06	2	\N
299	2026-11-05 20:02:00+07	LOCKED	52	9	1	5	9	2026-11-06	2	\N
300	2026-11-05 20:09:00+07	LOCKED	53	9	1	4	9	2026-11-06	2	\N
301	2026-11-05 20:16:00+07	LOCKED	54	9	2	6	9	2026-11-06	2	\N
302	2026-11-05 20:23:00+07	LOCKED	55	9	1	4	9	2026-11-06	2	\N
303	2026-11-05 20:30:00+07	LOCKED	56	9	1	4	9	2026-11-06	2	\N
304	2026-11-05 20:44:00+07	LOCKED	58	9	1	4	9	2026-11-06	2	\N
305	2026-11-05 20:51:00+07	LOCKED	59	9	1	4	9	2026-11-06	2	\N
306	2026-11-05 14:40:00+07	LOCKED	6	10	3	4	10	2026-11-06	3	\N
307	2026-11-05 15:01:00+07	LOCKED	9	10	3	4	10	2026-11-06	3	\N
308	2026-11-05 15:22:00+07	LOCKED	12	10	3	4	10	2026-11-06	3	\N
309	2026-11-05 15:43:00+07	LOCKED	15	10	3	5	10	2026-11-06	3	\N
310	2026-11-05 16:11:00+07	LOCKED	19	10	3	4	10	2026-11-06	3	\N
311	2026-11-05 16:32:00+07	LOCKED	22	10	3	4	10	2026-11-06	3	\N
312	2026-11-05 16:53:00+07	LOCKED	25	10	3	5	10	2026-11-06	3	\N
313	2026-11-05 17:14:00+07	LOCKED	28	10	3	4	10	2026-11-06	3	\N
314	2026-11-05 18:03:00+07	LOCKED	35	10	3	5	10	2026-11-06	3	\N
315	2026-11-05 18:24:00+07	LOCKED	38	10	3	4	10	2026-11-06	3	\N
316	2026-11-05 18:45:00+07	LOCKED	41	10	3	4	10	2026-11-06	3	\N
317	2026-11-05 19:34:00+07	LOCKED	48	10	3	4	10	2026-11-06	3	\N
318	2026-11-05 19:55:00+07	LOCKED	51	10	3	4	10	2026-11-06	3	\N
319	2026-11-05 20:16:00+07	LOCKED	54	10	3	4	10	2026-11-06	3	\N
320	2026-11-05 20:37:00+07	LOCKED	57	10	3	4	10	2026-11-06	3	\N
321	2026-11-08 14:12:00+07	LOCKED	2	11	1	5	11	2026-11-09	2	\N
322	2026-11-08 14:26:00+07	LOCKED	4	11	2	6	11	2026-11-09	2	\N
323	2026-11-08 14:33:00+07	LOCKED	5	11	1	4	11	2026-11-09	2	\N
324	2026-11-08 14:40:00+07	LOCKED	6	11	1	4	11	2026-11-09	2	\N
325	2026-11-08 14:47:00+07	LOCKED	7	11	2	6	11	2026-11-09	2	\N
326	2026-11-08 14:54:00+07	LOCKED	8	11	1	4	11	2026-11-09	2	\N
327	2026-11-08 15:01:00+07	LOCKED	9	11	1	4	11	2026-11-09	2	\N
328	2026-11-08 15:08:00+07	LOCKED	10	11	2	6	11	2026-11-09	2	\N
329	2026-11-08 15:15:00+07	LOCKED	11	11	1	4	11	2026-11-09	2	\N
330	2026-11-08 15:22:00+07	LOCKED	12	11	1	5	11	2026-11-09	2	\N
331	2026-11-08 15:36:00+07	LOCKED	14	11	1	4	11	2026-11-09	2	\N
332	2026-11-08 15:43:00+07	LOCKED	15	11	1	4	11	2026-11-09	2	\N
333	2026-11-08 15:57:00+07	LOCKED	17	11	1	5	11	2026-11-09	2	\N
334	2026-11-08 16:04:00+07	LOCKED	18	11	1	4	11	2026-11-09	2	\N
335	2026-11-08 16:11:00+07	LOCKED	19	11	1	4	11	2026-11-09	2	\N
336	2026-11-08 16:18:00+07	LOCKED	20	11	2	6	11	2026-11-09	2	\N
337	2026-11-08 16:25:00+07	LOCKED	21	11	1	4	11	2026-11-09	2	\N
338	2026-11-08 16:32:00+07	LOCKED	22	11	1	5	11	2026-11-09	2	\N
339	2026-11-08 16:39:00+07	LOCKED	23	11	2	6	11	2026-11-09	2	\N
340	2026-11-08 16:46:00+07	LOCKED	24	11	1	4	11	2026-11-09	2	\N
341	2026-11-08 16:53:00+07	LOCKED	25	11	1	4	11	2026-11-09	2	\N
342	2026-11-08 17:07:00+07	LOCKED	27	11	1	5	11	2026-11-09	2	\N
343	2026-11-08 17:14:00+07	LOCKED	28	11	1	4	11	2026-11-09	2	\N
344	2026-11-08 17:28:00+07	LOCKED	30	11	1	4	11	2026-11-09	2	\N
345	2026-11-08 17:35:00+07	LOCKED	31	11	1	4	11	2026-11-09	2	\N
346	2026-11-08 17:49:00+07	LOCKED	33	11	2	6	11	2026-11-09	2	\N
347	2026-11-08 17:56:00+07	LOCKED	34	11	1	4	11	2026-11-09	2	\N
348	2026-11-08 18:03:00+07	LOCKED	35	11	1	4	11	2026-11-09	2	\N
349	2026-11-08 18:10:00+07	LOCKED	36	11	2	6	11	2026-11-09	2	\N
350	2026-11-08 18:17:00+07	LOCKED	37	11	1	5	11	2026-11-09	2	\N
351	2026-11-08 18:24:00+07	LOCKED	38	11	1	4	11	2026-11-09	2	\N
352	2026-11-08 18:31:00+07	LOCKED	39	11	2	6	11	2026-11-09	2	\N
353	2026-11-08 18:38:00+07	LOCKED	40	11	1	4	11	2026-11-09	2	\N
354	2026-11-08 18:45:00+07	LOCKED	41	11	1	4	11	2026-11-09	2	\N
355	2026-11-08 18:59:00+07	LOCKED	43	11	1	4	11	2026-11-09	2	\N
356	2026-11-08 19:06:00+07	LOCKED	44	11	1	4	11	2026-11-09	2	\N
357	2026-11-08 19:20:00+07	LOCKED	46	11	2	6	11	2026-11-09	2	\N
358	2026-11-08 19:27:00+07	LOCKED	47	11	1	5	11	2026-11-09	2	\N
359	2026-11-08 19:34:00+07	LOCKED	48	11	1	4	11	2026-11-09	2	\N
360	2026-11-08 19:41:00+07	LOCKED	49	11	2	6	11	2026-11-09	2	\N
361	2026-11-08 19:48:00+07	LOCKED	50	11	1	4	11	2026-11-09	2	\N
362	2026-11-08 19:55:00+07	LOCKED	51	11	1	4	11	2026-11-09	2	\N
363	2026-11-08 20:02:00+07	LOCKED	52	11	2	6	11	2026-11-09	2	\N
364	2026-11-08 20:09:00+07	LOCKED	53	11	1	4	11	2026-11-09	2	\N
365	2026-11-08 20:16:00+07	LOCKED	54	11	1	4	11	2026-11-09	2	\N
366	2026-11-08 20:30:00+07	LOCKED	56	11	1	4	11	2026-11-09	2	\N
367	2026-11-08 20:37:00+07	LOCKED	57	11	1	5	11	2026-11-09	2	\N
368	2026-11-08 20:51:00+07	LOCKED	59	11	1	4	11	2026-11-09	2	\N
369	2026-11-08 14:26:00+07	LOCKED	4	12	3	4	12	2026-11-09	3	\N
370	2026-11-08 14:47:00+07	LOCKED	7	12	3	4	12	2026-11-09	3	\N
371	2026-11-08 15:08:00+07	LOCKED	10	12	3	5	12	2026-11-09	3	\N
372	2026-11-08 15:29:00+07	LOCKED	13	12	3	4	12	2026-11-09	3	\N
373	2026-11-08 16:18:00+07	LOCKED	20	12	3	5	12	2026-11-09	3	\N
374	2026-11-08 16:39:00+07	LOCKED	23	12	3	4	12	2026-11-09	3	\N
375	2026-11-08 17:00:00+07	LOCKED	26	12	3	4	12	2026-11-09	3	\N
376	2026-11-08 17:49:00+07	LOCKED	33	12	3	4	12	2026-11-09	3	\N
377	2026-11-08 18:10:00+07	LOCKED	36	12	3	4	12	2026-11-09	3	\N
378	2026-11-08 18:31:00+07	LOCKED	39	12	3	4	12	2026-11-09	3	\N
379	2026-11-08 18:52:00+07	LOCKED	42	12	3	4	12	2026-11-09	3	\N
380	2026-11-08 19:41:00+07	LOCKED	49	12	3	4	12	2026-11-09	3	\N
381	2026-11-08 20:02:00+07	LOCKED	52	12	3	4	12	2026-11-09	3	\N
382	2026-11-08 20:23:00+07	LOCKED	55	12	3	5	12	2026-11-09	3	\N
383	2026-11-09 14:12:00+07	LOCKED	2	13	1	4	13	2026-11-10	2	\N
384	2026-11-09 14:26:00+07	LOCKED	4	13	1	5	13	2026-11-10	2	\N
385	2026-11-09 14:33:00+07	LOCKED	5	13	1	4	13	2026-11-10	2	\N
386	2026-11-09 14:47:00+07	LOCKED	7	13	1	4	13	2026-11-10	2	\N
387	2026-11-09 14:54:00+07	LOCKED	8	13	1	4	13	2026-11-10	2	\N
388	2026-11-09 15:08:00+07	LOCKED	10	13	1	4	13	2026-11-10	2	\N
389	2026-11-09 15:15:00+07	LOCKED	11	13	1	4	13	2026-11-10	2	\N
390	2026-11-09 15:22:00+07	LOCKED	12	13	1	4	13	2026-11-10	2	\N
391	2026-11-09 15:29:00+07	LOCKED	13	13	1	4	13	2026-11-10	2	\N
392	2026-11-09 15:36:00+07	LOCKED	14	13	1	5	13	2026-11-10	2	\N
393	2026-11-09 15:43:00+07	LOCKED	15	13	1	4	13	2026-11-10	2	\N
394	2026-11-09 15:50:00+07	LOCKED	16	13	1	4	13	2026-11-10	2	\N
395	2026-11-09 15:57:00+07	LOCKED	17	13	1	4	13	2026-11-10	2	\N
396	2026-11-09 16:04:00+07	LOCKED	18	13	1	4	13	2026-11-10	2	\N
397	2026-11-09 16:18:00+07	LOCKED	20	13	1	4	13	2026-11-10	2	\N
398	2026-11-09 16:25:00+07	LOCKED	21	13	1	4	13	2026-11-10	2	\N
399	2026-11-09 16:39:00+07	LOCKED	23	13	1	4	13	2026-11-10	2	\N
400	2026-11-09 16:46:00+07	LOCKED	24	13	1	5	13	2026-11-10	2	\N
401	2026-11-09 16:53:00+07	LOCKED	25	13	1	4	13	2026-11-10	2	\N
402	2026-11-09 17:00:00+07	LOCKED	26	13	1	4	13	2026-11-10	2	\N
403	2026-11-09 17:07:00+07	LOCKED	27	13	1	4	13	2026-11-10	2	\N
404	2026-11-09 17:14:00+07	LOCKED	28	13	1	4	13	2026-11-10	2	\N
405	2026-11-09 17:21:00+07	LOCKED	29	13	1	5	13	2026-11-10	2	\N
406	2026-11-09 17:28:00+07	LOCKED	30	13	1	4	13	2026-11-10	2	\N
407	2026-11-09 17:35:00+07	LOCKED	31	13	1	4	13	2026-11-10	2	\N
408	2026-11-09 17:49:00+07	LOCKED	33	13	1	4	13	2026-11-10	2	\N
409	2026-11-09 17:56:00+07	LOCKED	34	13	1	5	13	2026-11-10	2	\N
410	2026-11-09 18:10:00+07	LOCKED	36	13	1	4	13	2026-11-10	2	\N
411	2026-11-09 18:17:00+07	LOCKED	37	13	1	4	13	2026-11-10	2	\N
412	2026-11-09 18:24:00+07	LOCKED	38	13	1	4	13	2026-11-10	2	\N
413	2026-11-09 18:31:00+07	LOCKED	39	13	1	5	13	2026-11-10	2	\N
414	2026-11-09 18:38:00+07	LOCKED	40	13	1	4	13	2026-11-10	2	\N
415	2026-11-09 18:45:00+07	LOCKED	41	13	1	4	13	2026-11-10	2	\N
416	2026-11-09 18:52:00+07	LOCKED	42	13	1	4	13	2026-11-10	2	\N
417	2026-11-09 18:59:00+07	LOCKED	43	13	1	4	13	2026-11-10	2	\N
418	2026-11-09 19:06:00+07	LOCKED	44	13	1	5	13	2026-11-10	2	\N
419	2026-11-09 19:13:00+07	LOCKED	45	13	1	4	13	2026-11-10	2	\N
420	2026-11-09 19:20:00+07	LOCKED	46	13	1	4	13	2026-11-10	2	\N
421	2026-11-09 19:27:00+07	LOCKED	47	13	1	4	13	2026-11-10	2	\N
422	2026-11-09 19:41:00+07	LOCKED	49	13	1	5	13	2026-11-10	2	\N
423	2026-11-09 19:48:00+07	LOCKED	50	13	1	4	13	2026-11-10	2	\N
424	2026-11-09 20:02:00+07	LOCKED	52	13	1	4	13	2026-11-10	2	\N
425	2026-11-09 20:09:00+07	LOCKED	53	13	1	4	13	2026-11-10	2	\N
426	2026-11-09 20:16:00+07	LOCKED	54	13	1	5	13	2026-11-10	2	\N
427	2026-11-09 20:23:00+07	LOCKED	55	13	1	4	13	2026-11-10	2	\N
428	2026-11-09 20:30:00+07	LOCKED	56	13	1	4	13	2026-11-10	2	\N
429	2026-11-09 20:37:00+07	LOCKED	57	13	1	4	13	2026-11-10	2	\N
430	2026-11-09 20:44:00+07	LOCKED	58	13	1	4	13	2026-11-10	2	\N
431	2026-11-09 20:51:00+07	LOCKED	59	13	1	5	13	2026-11-10	2	\N
432	2026-11-09 14:19:00+07	LOCKED	3	14	3	4	14	2026-11-10	3	\N
433	2026-11-09 15:08:00+07	LOCKED	10	14	3	4	14	2026-11-10	3	\N
434	2026-11-09 15:29:00+07	LOCKED	13	14	3	4	14	2026-11-10	3	\N
435	2026-11-09 15:50:00+07	LOCKED	16	14	3	4	14	2026-11-10	3	\N
436	2026-11-09 16:11:00+07	LOCKED	19	14	3	4	14	2026-11-10	3	\N
437	2026-11-09 17:00:00+07	LOCKED	26	14	3	4	14	2026-11-10	3	\N
438	2026-11-09 17:21:00+07	LOCKED	29	14	3	4	14	2026-11-10	3	\N
439	2026-11-09 17:42:00+07	LOCKED	32	14	3	5	14	2026-11-10	3	\N
440	2026-11-09 18:31:00+07	LOCKED	39	14	3	4	14	2026-11-10	3	\N
441	2026-11-09 18:52:00+07	LOCKED	42	14	3	5	14	2026-11-10	3	\N
442	2026-11-09 19:13:00+07	LOCKED	45	14	3	4	14	2026-11-10	3	\N
443	2026-11-09 19:34:00+07	LOCKED	48	14	3	4	14	2026-11-10	3	\N
444	2026-11-09 20:23:00+07	LOCKED	55	14	3	4	14	2026-11-10	3	\N
445	2026-11-09 20:44:00+07	LOCKED	58	14	3	4	14	2026-11-10	3	\N
446	2026-11-10 14:12:00+07	LOCKED	2	15	1	4	15	2026-11-11	2	\N
447	2026-11-10 14:19:00+07	LOCKED	3	15	2	6	15	2026-11-11	2	\N
448	2026-11-10 14:26:00+07	LOCKED	4	15	1	4	15	2026-11-11	2	\N
449	2026-11-10 14:33:00+07	LOCKED	5	15	1	4	15	2026-11-11	2	\N
450	2026-11-10 14:40:00+07	LOCKED	6	15	2	6	15	2026-11-11	2	\N
451	2026-11-10 14:47:00+07	LOCKED	7	15	1	4	15	2026-11-11	2	\N
452	2026-11-10 14:54:00+07	LOCKED	8	15	1	4	15	2026-11-11	2	\N
453	2026-11-10 15:08:00+07	LOCKED	10	15	1	4	15	2026-11-11	2	\N
454	2026-11-10 15:15:00+07	LOCKED	11	15	1	5	15	2026-11-11	2	\N
455	2026-11-10 15:29:00+07	LOCKED	13	15	1	4	15	2026-11-11	2	\N
456	2026-11-10 15:36:00+07	LOCKED	14	15	1	4	15	2026-11-11	2	\N
457	2026-11-10 15:43:00+07	LOCKED	15	15	1	4	15	2026-11-11	2	\N
458	2026-11-10 15:50:00+07	LOCKED	16	15	2	6	15	2026-11-11	2	\N
459	2026-11-10 15:57:00+07	LOCKED	17	15	1	4	15	2026-11-11	2	\N
460	2026-11-10 16:04:00+07	LOCKED	18	15	1	4	15	2026-11-11	2	\N
461	2026-11-10 16:11:00+07	LOCKED	19	15	2	6	15	2026-11-11	2	\N
462	2026-11-10 16:18:00+07	LOCKED	20	15	1	4	15	2026-11-11	2	\N
463	2026-11-10 16:25:00+07	LOCKED	21	15	1	5	15	2026-11-11	2	\N
464	2026-11-10 16:32:00+07	LOCKED	22	15	2	6	15	2026-11-11	2	\N
465	2026-11-10 16:39:00+07	LOCKED	23	15	1	4	15	2026-11-11	2	\N
466	2026-11-10 16:46:00+07	LOCKED	24	15	1	4	15	2026-11-11	2	\N
467	2026-11-10 17:00:00+07	LOCKED	26	15	1	5	15	2026-11-11	2	\N
468	2026-11-10 17:07:00+07	LOCKED	27	15	1	4	15	2026-11-11	2	\N
469	2026-11-10 17:21:00+07	LOCKED	29	15	2	6	15	2026-11-11	2	\N
470	2026-11-10 17:28:00+07	LOCKED	30	15	1	4	15	2026-11-11	2	\N
471	2026-11-10 17:35:00+07	LOCKED	31	15	1	5	15	2026-11-11	2	\N
472	2026-11-10 17:42:00+07	LOCKED	32	15	2	6	15	2026-11-11	2	\N
473	2026-11-10 17:49:00+07	LOCKED	33	15	1	4	15	2026-11-11	2	\N
474	2026-11-10 17:56:00+07	LOCKED	34	15	1	4	15	2026-11-11	2	\N
475	2026-11-10 18:03:00+07	LOCKED	35	15	2	6	15	2026-11-11	2	\N
476	2026-11-10 18:10:00+07	LOCKED	36	15	1	5	15	2026-11-11	2	\N
477	2026-11-10 18:17:00+07	LOCKED	37	15	1	4	15	2026-11-11	2	\N
478	2026-11-10 18:31:00+07	LOCKED	39	15	1	4	15	2026-11-11	2	\N
479	2026-11-10 18:38:00+07	LOCKED	40	15	1	4	15	2026-11-11	2	\N
480	2026-11-10 18:52:00+07	LOCKED	42	15	1	4	15	2026-11-11	2	\N
481	2026-11-10 18:59:00+07	LOCKED	43	15	1	4	15	2026-11-11	2	\N
482	2026-11-10 19:06:00+07	LOCKED	44	15	1	4	15	2026-11-11	2	\N
483	2026-11-10 19:13:00+07	LOCKED	45	15	2	6	15	2026-11-11	2	\N
484	2026-11-10 19:20:00+07	LOCKED	46	15	1	5	15	2026-11-11	2	\N
485	2026-11-10 19:27:00+07	LOCKED	47	15	1	4	15	2026-11-11	2	\N
486	2026-11-10 19:34:00+07	LOCKED	48	15	2	6	15	2026-11-11	2	\N
487	2026-11-10 19:41:00+07	LOCKED	49	15	1	4	15	2026-11-11	2	\N
488	2026-11-10 19:48:00+07	LOCKED	50	15	1	4	15	2026-11-11	2	\N
489	2026-11-10 19:55:00+07	LOCKED	51	15	2	6	15	2026-11-11	2	\N
490	2026-11-10 20:02:00+07	LOCKED	52	15	1	4	15	2026-11-11	2	\N
491	2026-11-10 20:09:00+07	LOCKED	53	15	1	4	15	2026-11-11	2	\N
492	2026-11-10 20:23:00+07	LOCKED	55	15	1	4	15	2026-11-11	2	\N
493	2026-11-10 20:30:00+07	LOCKED	56	15	1	5	15	2026-11-11	2	\N
494	2026-11-10 20:44:00+07	LOCKED	58	15	2	6	15	2026-11-11	2	\N
495	2026-11-10 20:51:00+07	LOCKED	59	15	1	4	15	2026-11-11	2	\N
496	2026-11-10 14:19:00+07	LOCKED	3	16	3	4	16	2026-11-11	3	\N
497	2026-11-10 14:40:00+07	LOCKED	6	16	3	4	16	2026-11-11	3	\N
498	2026-11-10 15:01:00+07	LOCKED	9	16	3	5	16	2026-11-11	3	\N
499	2026-11-10 15:50:00+07	LOCKED	16	16	3	4	16	2026-11-11	3	\N
500	2026-11-10 16:11:00+07	LOCKED	19	16	3	5	16	2026-11-11	3	\N
501	2026-11-10 16:32:00+07	LOCKED	22	16	3	4	16	2026-11-11	3	\N
502	2026-11-10 16:53:00+07	LOCKED	25	16	3	4	16	2026-11-11	3	\N
503	2026-11-10 17:42:00+07	LOCKED	32	16	3	4	16	2026-11-11	3	\N
504	2026-11-10 18:03:00+07	LOCKED	35	16	3	4	16	2026-11-11	3	\N
505	2026-11-10 18:24:00+07	LOCKED	38	16	3	4	16	2026-11-11	3	\N
506	2026-11-10 19:13:00+07	LOCKED	45	16	3	4	16	2026-11-11	3	\N
507	2026-11-10 19:34:00+07	LOCKED	48	16	3	4	16	2026-11-11	3	\N
508	2026-11-10 19:55:00+07	LOCKED	51	16	3	4	16	2026-11-11	3	\N
509	2026-11-10 20:16:00+07	LOCKED	54	16	3	5	16	2026-11-11	3	\N
510	2026-11-10 20:44:00+07	LOCKED	58	16	3	4	16	2026-11-11	3	\N
511	2026-11-11 14:19:00+07	LOCKED	3	17	1	5	17	2026-11-12	2	\N
512	2026-11-11 14:26:00+07	LOCKED	4	17	1	4	17	2026-11-12	2	\N
513	2026-11-11 14:40:00+07	LOCKED	6	17	1	4	17	2026-11-12	2	\N
514	2026-11-11 14:47:00+07	LOCKED	7	17	1	4	17	2026-11-12	2	\N
515	2026-11-11 14:54:00+07	LOCKED	8	17	1	5	17	2026-11-12	2	\N
516	2026-11-11 15:01:00+07	LOCKED	9	17	1	4	17	2026-11-12	2	\N
517	2026-11-11 15:08:00+07	LOCKED	10	17	1	4	17	2026-11-12	2	\N
518	2026-11-11 15:15:00+07	LOCKED	11	17	1	4	17	2026-11-12	2	\N
519	2026-11-11 15:22:00+07	LOCKED	12	17	1	4	17	2026-11-12	2	\N
520	2026-11-11 15:29:00+07	LOCKED	13	17	1	5	17	2026-11-12	2	\N
521	2026-11-11 15:36:00+07	LOCKED	14	17	1	4	17	2026-11-12	2	\N
522	2026-11-11 15:50:00+07	LOCKED	16	17	1	4	17	2026-11-12	2	\N
523	2026-11-11 15:57:00+07	LOCKED	17	17	1	4	17	2026-11-12	2	\N
524	2026-11-11 16:11:00+07	LOCKED	19	17	1	4	17	2026-11-12	2	\N
525	2026-11-11 16:18:00+07	LOCKED	20	17	1	4	17	2026-11-12	2	\N
526	2026-11-11 16:25:00+07	LOCKED	21	17	1	4	17	2026-11-12	2	\N
527	2026-11-11 16:32:00+07	LOCKED	22	17	1	4	17	2026-11-12	2	\N
528	2026-11-11 16:39:00+07	LOCKED	23	17	1	5	17	2026-11-12	2	\N
529	2026-11-11 16:46:00+07	LOCKED	24	17	1	4	17	2026-11-12	2	\N
530	2026-11-11 16:53:00+07	LOCKED	25	17	1	4	17	2026-11-12	2	\N
531	2026-11-11 17:00:00+07	LOCKED	26	17	1	4	17	2026-11-12	2	\N
532	2026-11-11 17:07:00+07	LOCKED	27	17	1	4	17	2026-11-12	2	\N
533	2026-11-11 17:14:00+07	LOCKED	28	17	1	5	17	2026-11-12	2	\N
534	2026-11-11 17:21:00+07	LOCKED	29	17	1	4	17	2026-11-12	2	\N
535	2026-11-11 17:28:00+07	LOCKED	30	17	1	4	17	2026-11-12	2	\N
536	2026-11-11 17:42:00+07	LOCKED	32	17	1	4	17	2026-11-12	2	\N
537	2026-11-11 17:49:00+07	LOCKED	33	17	1	5	17	2026-11-12	2	\N
538	2026-11-11 18:03:00+07	LOCKED	35	17	1	4	17	2026-11-12	2	\N
539	2026-11-11 18:10:00+07	LOCKED	36	17	1	4	17	2026-11-12	2	\N
540	2026-11-11 18:17:00+07	LOCKED	37	17	1	4	17	2026-11-12	2	\N
541	2026-11-11 18:24:00+07	LOCKED	38	17	1	5	17	2026-11-12	2	\N
542	2026-11-11 18:31:00+07	LOCKED	39	17	1	4	17	2026-11-12	2	\N
543	2026-11-11 18:38:00+07	LOCKED	40	17	1	4	17	2026-11-12	2	\N
544	2026-11-11 18:45:00+07	LOCKED	41	17	1	4	17	2026-11-12	2	\N
545	2026-11-11 18:52:00+07	LOCKED	42	17	1	4	17	2026-11-12	2	\N
546	2026-11-11 18:59:00+07	LOCKED	43	17	1	5	17	2026-11-12	2	\N
547	2026-11-11 19:13:00+07	LOCKED	45	17	1	4	17	2026-11-12	2	\N
548	2026-11-11 19:20:00+07	LOCKED	46	17	1	4	17	2026-11-12	2	\N
549	2026-11-11 19:34:00+07	LOCKED	48	17	1	5	17	2026-11-12	2	\N
550	2026-11-11 19:41:00+07	LOCKED	49	17	1	4	17	2026-11-12	2	\N
551	2026-11-11 19:48:00+07	LOCKED	50	17	1	4	17	2026-11-12	2	\N
552	2026-11-11 19:55:00+07	LOCKED	51	17	1	4	17	2026-11-12	2	\N
553	2026-11-11 20:02:00+07	LOCKED	52	17	1	4	17	2026-11-12	2	\N
554	2026-11-11 20:09:00+07	LOCKED	53	17	1	5	17	2026-11-12	2	\N
555	2026-11-11 20:16:00+07	LOCKED	54	17	1	4	17	2026-11-12	2	\N
556	2026-11-11 20:23:00+07	LOCKED	55	17	1	4	17	2026-11-12	2	\N
557	2026-11-11 20:30:00+07	LOCKED	56	17	1	4	17	2026-11-12	2	\N
558	2026-11-11 20:44:00+07	LOCKED	58	17	1	5	17	2026-11-12	2	\N
559	2026-11-11 20:51:00+07	LOCKED	59	17	1	4	17	2026-11-12	2	\N
560	2026-11-11 14:12:00+07	LOCKED	2	18	3	4	18	2026-11-12	3	\N
561	2026-11-11 15:01:00+07	LOCKED	9	18	3	4	18	2026-11-12	3	\N
562	2026-11-11 15:22:00+07	LOCKED	12	18	3	4	18	2026-11-12	3	\N
563	2026-11-11 15:43:00+07	LOCKED	15	18	3	4	18	2026-11-12	3	\N
564	2026-11-11 16:32:00+07	LOCKED	22	18	3	4	18	2026-11-12	3	\N
565	2026-11-11 16:53:00+07	LOCKED	25	18	3	4	18	2026-11-12	3	\N
566	2026-11-11 17:14:00+07	LOCKED	28	18	3	4	18	2026-11-12	3	\N
567	2026-11-11 17:35:00+07	LOCKED	31	18	3	5	18	2026-11-12	3	\N
568	2026-11-11 18:03:00+07	LOCKED	35	18	3	4	18	2026-11-12	3	\N
569	2026-11-11 18:24:00+07	LOCKED	38	18	3	4	18	2026-11-12	3	\N
570	2026-11-11 18:45:00+07	LOCKED	41	18	3	5	18	2026-11-12	3	\N
571	2026-11-11 19:06:00+07	LOCKED	44	18	3	4	18	2026-11-12	3	\N
572	2026-11-11 19:55:00+07	LOCKED	51	18	3	5	18	2026-11-12	3	\N
573	2026-11-11 20:16:00+07	LOCKED	54	18	3	4	18	2026-11-12	3	\N
574	2026-11-11 20:37:00+07	LOCKED	57	18	3	4	18	2026-11-12	3	\N
575	2026-11-12 14:12:00+07	LOCKED	2	19	2	6	19	2026-11-13	2	\N
576	2026-11-12 14:19:00+07	LOCKED	3	19	1	4	19	2026-11-13	2	\N
577	2026-11-12 14:26:00+07	LOCKED	4	19	1	4	19	2026-11-13	2	\N
578	2026-11-12 14:33:00+07	LOCKED	5	19	2	6	19	2026-11-13	2	\N
579	2026-11-12 14:40:00+07	LOCKED	6	19	1	4	19	2026-11-13	2	\N
580	2026-11-12 14:47:00+07	LOCKED	7	19	1	4	19	2026-11-13	2	\N
581	2026-11-12 15:01:00+07	LOCKED	9	19	1	4	19	2026-11-13	2	\N
582	2026-11-12 15:08:00+07	LOCKED	10	19	1	5	19	2026-11-13	2	\N
583	2026-11-12 15:22:00+07	LOCKED	12	19	2	6	19	2026-11-13	2	\N
584	2026-11-12 15:29:00+07	LOCKED	13	19	1	4	19	2026-11-13	2	\N
585	2026-11-12 15:36:00+07	LOCKED	14	19	1	4	19	2026-11-13	2	\N
586	2026-11-12 15:43:00+07	LOCKED	15	19	2	6	19	2026-11-13	2	\N
587	2026-11-12 15:50:00+07	LOCKED	16	19	1	4	19	2026-11-13	2	\N
588	2026-11-12 15:57:00+07	LOCKED	17	19	1	4	19	2026-11-13	2	\N
589	2026-11-12 16:04:00+07	LOCKED	18	19	2	6	19	2026-11-13	2	\N
590	2026-11-12 16:11:00+07	LOCKED	19	19	1	4	19	2026-11-13	2	\N
591	2026-11-12 16:18:00+07	LOCKED	20	19	1	5	19	2026-11-13	2	\N
592	2026-11-12 16:32:00+07	LOCKED	22	19	1	4	19	2026-11-13	2	\N
593	2026-11-12 16:39:00+07	LOCKED	23	19	1	4	19	2026-11-13	2	\N
594	2026-11-12 16:53:00+07	LOCKED	25	19	1	5	19	2026-11-13	2	\N
595	2026-11-12 17:00:00+07	LOCKED	26	19	1	4	19	2026-11-13	2	\N
596	2026-11-12 17:07:00+07	LOCKED	27	19	1	4	19	2026-11-13	2	\N
597	2026-11-12 17:14:00+07	LOCKED	28	19	2	6	19	2026-11-13	2	\N
598	2026-11-12 17:21:00+07	LOCKED	29	19	1	4	19	2026-11-13	2	\N
599	2026-11-12 17:28:00+07	LOCKED	30	19	1	5	19	2026-11-13	2	\N
600	2026-11-12 17:35:00+07	LOCKED	31	19	2	6	19	2026-11-13	2	\N
601	2026-11-12 17:42:00+07	LOCKED	32	19	1	4	19	2026-11-13	2	\N
602	2026-11-12 17:49:00+07	LOCKED	33	19	1	4	19	2026-11-13	2	\N
603	2026-11-12 18:03:00+07	LOCKED	35	19	1	5	19	2026-11-13	2	\N
604	2026-11-12 18:10:00+07	LOCKED	36	19	1	4	19	2026-11-13	2	\N
605	2026-11-12 18:24:00+07	LOCKED	38	19	1	4	19	2026-11-13	2	\N
606	2026-11-12 18:31:00+07	LOCKED	39	19	1	4	19	2026-11-13	2	\N
607	2026-11-12 18:45:00+07	LOCKED	41	19	2	6	19	2026-11-13	2	\N
608	2026-11-12 18:52:00+07	LOCKED	42	19	1	4	19	2026-11-13	2	\N
609	2026-11-12 18:59:00+07	LOCKED	43	19	1	4	19	2026-11-13	2	\N
610	2026-11-12 19:06:00+07	LOCKED	44	19	2	6	19	2026-11-13	2	\N
611	2026-11-12 19:13:00+07	LOCKED	45	19	1	5	19	2026-11-13	2	\N
612	2026-11-12 19:20:00+07	LOCKED	46	19	1	4	19	2026-11-13	2	\N
613	2026-11-12 19:27:00+07	LOCKED	47	19	2	6	19	2026-11-13	2	\N
614	2026-11-12 19:34:00+07	LOCKED	48	19	1	4	19	2026-11-13	2	\N
615	2026-11-12 19:41:00+07	LOCKED	49	19	1	4	19	2026-11-13	2	\N
616	2026-11-12 19:55:00+07	LOCKED	51	19	1	4	19	2026-11-13	2	\N
617	2026-11-12 20:02:00+07	LOCKED	52	19	1	4	19	2026-11-13	2	\N
618	2026-11-12 20:16:00+07	LOCKED	54	19	2	6	19	2026-11-13	2	\N
619	2026-11-12 20:23:00+07	LOCKED	55	19	1	5	19	2026-11-13	2	\N
620	2026-11-12 20:30:00+07	LOCKED	56	19	1	4	19	2026-11-13	2	\N
621	2026-11-12 20:37:00+07	LOCKED	57	19	2	6	19	2026-11-13	2	\N
622	2026-11-12 20:44:00+07	LOCKED	58	19	1	4	19	2026-11-13	2	\N
623	2026-11-12 20:51:00+07	LOCKED	59	19	1	4	19	2026-11-13	2	\N
624	2026-11-12 14:12:00+07	LOCKED	2	20	3	4	20	2026-11-13	3	\N
625	2026-11-12 14:33:00+07	LOCKED	5	20	3	4	20	2026-11-13	3	\N
626	2026-11-12 14:54:00+07	LOCKED	8	20	3	5	20	2026-11-13	3	\N
627	2026-11-12 15:22:00+07	LOCKED	12	20	3	4	20	2026-11-13	3	\N
628	2026-11-12 15:43:00+07	LOCKED	15	20	3	4	20	2026-11-13	3	\N
629	2026-11-12 16:04:00+07	LOCKED	18	20	3	5	20	2026-11-13	3	\N
630	2026-11-12 16:25:00+07	LOCKED	21	20	3	4	20	2026-11-13	3	\N
631	2026-11-12 17:14:00+07	LOCKED	28	20	3	5	20	2026-11-13	3	\N
632	2026-11-12 17:35:00+07	LOCKED	31	20	3	4	20	2026-11-13	3	\N
633	2026-11-12 17:56:00+07	LOCKED	34	20	3	4	20	2026-11-13	3	\N
634	2026-11-12 18:45:00+07	LOCKED	41	20	3	4	20	2026-11-13	3	\N
635	2026-11-12 19:06:00+07	LOCKED	44	20	3	4	20	2026-11-13	3	\N
636	2026-11-12 19:27:00+07	LOCKED	47	20	3	4	20	2026-11-13	3	\N
637	2026-11-12 19:48:00+07	LOCKED	50	20	3	4	20	2026-11-13	3	\N
638	2026-11-12 20:37:00+07	LOCKED	57	20	3	4	20	2026-11-13	3	\N
639	2026-11-15 14:12:00+07	LOCKED	2	21	1	4	21	2026-11-16	2	\N
640	2026-11-15 14:19:00+07	LOCKED	3	21	2	6	21	2026-11-16	2	\N
641	2026-11-15 14:26:00+07	LOCKED	4	21	1	4	21	2026-11-16	2	\N
642	2026-11-15 14:33:00+07	LOCKED	5	21	1	5	21	2026-11-16	2	\N
643	2026-11-15 14:47:00+07	LOCKED	7	21	1	4	21	2026-11-16	2	\N
644	2026-11-15 14:54:00+07	LOCKED	8	21	1	4	21	2026-11-16	2	\N
645	2026-11-15 15:08:00+07	LOCKED	10	21	1	5	21	2026-11-16	2	\N
646	2026-11-15 15:15:00+07	LOCKED	11	21	1	4	21	2026-11-16	2	\N
647	2026-11-15 15:22:00+07	LOCKED	12	21	1	4	21	2026-11-16	2	\N
648	2026-11-15 15:29:00+07	LOCKED	13	21	2	6	21	2026-11-16	2	\N
649	2026-11-15 15:36:00+07	LOCKED	14	21	1	4	21	2026-11-16	2	\N
650	2026-11-15 15:43:00+07	LOCKED	15	21	1	5	21	2026-11-16	2	\N
651	2026-11-15 15:50:00+07	LOCKED	16	21	2	6	21	2026-11-16	2	\N
652	2026-11-15 15:57:00+07	LOCKED	17	21	1	4	21	2026-11-16	2	\N
653	2026-11-15 16:04:00+07	LOCKED	18	21	1	4	21	2026-11-16	2	\N
654	2026-11-15 16:18:00+07	LOCKED	20	21	1	5	21	2026-11-16	2	\N
655	2026-11-15 16:25:00+07	LOCKED	21	21	1	4	21	2026-11-16	2	\N
656	2026-11-15 16:39:00+07	LOCKED	23	21	1	4	21	2026-11-16	2	\N
657	2026-11-15 16:46:00+07	LOCKED	24	21	1	4	21	2026-11-16	2	\N
658	2026-11-15 17:00:00+07	LOCKED	26	21	2	6	21	2026-11-16	2	\N
659	2026-11-15 17:07:00+07	LOCKED	27	21	1	4	21	2026-11-16	2	\N
660	2026-11-15 17:14:00+07	LOCKED	28	21	1	4	21	2026-11-16	2	\N
661	2026-11-15 17:21:00+07	LOCKED	29	21	2	6	21	2026-11-16	2	\N
662	2026-11-15 17:28:00+07	LOCKED	30	21	1	5	21	2026-11-16	2	\N
663	2026-11-15 17:35:00+07	LOCKED	31	21	1	4	21	2026-11-16	2	\N
664	2026-11-15 17:42:00+07	LOCKED	32	21	2	6	21	2026-11-16	2	\N
665	2026-11-15 17:49:00+07	LOCKED	33	21	1	4	21	2026-11-16	2	\N
666	2026-11-15 17:56:00+07	LOCKED	34	21	1	4	21	2026-11-16	2	\N
667	2026-11-15 18:10:00+07	LOCKED	36	21	1	4	21	2026-11-16	2	\N
668	2026-11-15 18:17:00+07	LOCKED	37	21	1	4	21	2026-11-16	2	\N
669	2026-11-15 18:31:00+07	LOCKED	39	21	2	6	21	2026-11-16	2	\N
670	2026-11-15 18:38:00+07	LOCKED	40	21	1	5	21	2026-11-16	2	\N
671	2026-11-15 18:45:00+07	LOCKED	41	21	1	4	21	2026-11-16	2	\N
672	2026-11-15 18:52:00+07	LOCKED	42	21	2	6	21	2026-11-16	2	\N
673	2026-11-15 18:59:00+07	LOCKED	43	21	1	4	21	2026-11-16	2	\N
674	2026-11-15 19:06:00+07	LOCKED	44	21	1	4	21	2026-11-16	2	\N
675	2026-11-15 19:13:00+07	LOCKED	45	21	2	6	21	2026-11-16	2	\N
676	2026-11-15 19:20:00+07	LOCKED	46	21	1	4	21	2026-11-16	2	\N
677	2026-11-15 19:27:00+07	LOCKED	47	21	1	4	21	2026-11-16	2	\N
678	2026-11-15 19:41:00+07	LOCKED	49	21	1	4	21	2026-11-16	2	\N
679	2026-11-15 19:48:00+07	LOCKED	50	21	1	5	21	2026-11-16	2	\N
680	2026-11-15 20:02:00+07	LOCKED	52	21	1	4	21	2026-11-16	2	\N
681	2026-11-15 20:09:00+07	LOCKED	53	21	1	4	21	2026-11-16	2	\N
682	2026-11-15 20:16:00+07	LOCKED	54	21	1	4	21	2026-11-16	2	\N
683	2026-11-15 20:23:00+07	LOCKED	55	21	2	6	21	2026-11-16	2	\N
684	2026-11-15 20:30:00+07	LOCKED	56	21	1	4	21	2026-11-16	2	\N
685	2026-11-15 20:37:00+07	LOCKED	57	21	1	4	21	2026-11-16	2	\N
686	2026-11-15 20:44:00+07	LOCKED	58	21	2	6	21	2026-11-16	2	\N
687	2026-11-15 20:51:00+07	LOCKED	59	21	1	4	21	2026-11-16	2	\N
688	2026-11-15 14:19:00+07	LOCKED	3	22	3	5	22	2026-11-16	3	\N
689	2026-11-15 14:40:00+07	LOCKED	6	22	3	4	22	2026-11-16	3	\N
690	2026-11-15 15:29:00+07	LOCKED	13	22	3	5	22	2026-11-16	3	\N
691	2026-11-15 15:50:00+07	LOCKED	16	22	3	4	22	2026-11-16	3	\N
692	2026-11-15 16:11:00+07	LOCKED	19	22	3	4	22	2026-11-16	3	\N
693	2026-11-15 17:00:00+07	LOCKED	26	22	3	4	22	2026-11-16	3	\N
694	2026-11-15 17:21:00+07	LOCKED	29	22	3	4	22	2026-11-16	3	\N
695	2026-11-15 17:42:00+07	LOCKED	32	22	3	4	22	2026-11-16	3	\N
696	2026-11-15 18:03:00+07	LOCKED	35	22	3	4	22	2026-11-16	3	\N
697	2026-11-15 18:52:00+07	LOCKED	42	22	3	4	22	2026-11-16	3	\N
698	2026-11-15 19:13:00+07	LOCKED	45	22	3	4	22	2026-11-16	3	\N
699	2026-11-15 19:34:00+07	LOCKED	48	22	3	5	22	2026-11-16	3	\N
700	2026-11-15 20:23:00+07	LOCKED	55	22	3	4	22	2026-11-16	3	\N
701	2026-11-15 20:44:00+07	LOCKED	58	22	3	5	22	2026-11-16	3	\N
702	2026-11-16 14:19:00+07	LOCKED	3	23	1	4	23	2026-11-17	2	\N
703	2026-11-16 14:26:00+07	LOCKED	4	23	1	4	23	2026-11-17	2	\N
704	2026-11-16 14:33:00+07	LOCKED	5	23	1	4	23	2026-11-17	2	\N
705	2026-11-16 14:40:00+07	LOCKED	6	23	1	4	23	2026-11-17	2	\N
706	2026-11-16 14:47:00+07	LOCKED	7	23	1	5	23	2026-11-17	2	\N
707	2026-11-16 14:54:00+07	LOCKED	8	23	1	4	23	2026-11-17	2	\N
708	2026-11-16 15:01:00+07	LOCKED	9	23	1	4	23	2026-11-17	2	\N
709	2026-11-16 15:08:00+07	LOCKED	10	23	1	4	23	2026-11-17	2	\N
710	2026-11-16 15:15:00+07	LOCKED	11	23	1	4	23	2026-11-17	2	\N
711	2026-11-16 15:29:00+07	LOCKED	13	23	1	4	23	2026-11-17	2	\N
712	2026-11-16 15:36:00+07	LOCKED	14	23	1	4	23	2026-11-17	2	\N
713	2026-11-16 15:50:00+07	LOCKED	16	23	1	4	23	2026-11-17	2	\N
714	2026-11-16 15:57:00+07	LOCKED	17	23	1	5	23	2026-11-17	2	\N
715	2026-11-16 16:04:00+07	LOCKED	18	23	1	4	23	2026-11-17	2	\N
716	2026-11-16 16:11:00+07	LOCKED	19	23	1	4	23	2026-11-17	2	\N
717	2026-11-16 16:18:00+07	LOCKED	20	23	1	4	23	2026-11-17	2	\N
718	2026-11-16 16:25:00+07	LOCKED	21	23	1	4	23	2026-11-17	2	\N
719	2026-11-16 16:32:00+07	LOCKED	22	23	1	5	23	2026-11-17	2	\N
720	2026-11-16 16:39:00+07	LOCKED	23	23	1	4	23	2026-11-17	2	\N
721	2026-11-16 16:46:00+07	LOCKED	24	23	1	4	23	2026-11-17	2	\N
722	2026-11-16 17:00:00+07	LOCKED	26	23	1	4	23	2026-11-17	2	\N
723	2026-11-16 17:07:00+07	LOCKED	27	23	1	5	23	2026-11-17	2	\N
724	2026-11-16 17:21:00+07	LOCKED	29	23	1	4	23	2026-11-17	2	\N
725	2026-11-16 17:28:00+07	LOCKED	30	23	1	4	23	2026-11-17	2	\N
726	2026-11-16 17:35:00+07	LOCKED	31	23	1	4	23	2026-11-17	2	\N
727	2026-11-16 17:42:00+07	LOCKED	32	23	1	5	23	2026-11-17	2	\N
728	2026-11-16 17:49:00+07	LOCKED	33	23	1	4	23	2026-11-17	2	\N
729	2026-11-16 17:56:00+07	LOCKED	34	23	1	4	23	2026-11-17	2	\N
730	2026-11-16 18:03:00+07	LOCKED	35	23	1	4	23	2026-11-17	2	\N
731	2026-11-16 18:10:00+07	LOCKED	36	23	1	4	23	2026-11-17	2	\N
732	2026-11-16 18:17:00+07	LOCKED	37	23	1	5	23	2026-11-17	2	\N
733	2026-11-16 18:24:00+07	LOCKED	38	23	1	4	23	2026-11-17	2	\N
734	2026-11-16 18:31:00+07	LOCKED	39	23	1	4	23	2026-11-17	2	\N
735	2026-11-16 18:38:00+07	LOCKED	40	23	1	4	23	2026-11-17	2	\N
736	2026-11-16 18:52:00+07	LOCKED	42	23	1	5	23	2026-11-17	2	\N
737	2026-11-16 18:59:00+07	LOCKED	43	23	1	4	23	2026-11-17	2	\N
738	2026-11-16 19:13:00+07	LOCKED	45	23	1	4	23	2026-11-17	2	\N
739	2026-11-16 19:20:00+07	LOCKED	46	23	1	4	23	2026-11-17	2	\N
740	2026-11-16 19:27:00+07	LOCKED	47	23	1	5	23	2026-11-17	2	\N
741	2026-11-16 19:34:00+07	LOCKED	48	23	1	4	23	2026-11-17	2	\N
742	2026-11-16 19:41:00+07	LOCKED	49	23	1	4	23	2026-11-17	2	\N
743	2026-11-16 19:48:00+07	LOCKED	50	23	1	4	23	2026-11-17	2	\N
744	2026-11-16 19:55:00+07	LOCKED	51	23	1	4	23	2026-11-17	2	\N
745	2026-11-16 20:02:00+07	LOCKED	52	23	1	5	23	2026-11-17	2	\N
746	2026-11-16 20:09:00+07	LOCKED	53	23	1	4	23	2026-11-17	2	\N
747	2026-11-16 20:23:00+07	LOCKED	55	23	1	4	23	2026-11-17	2	\N
748	2026-11-16 20:30:00+07	LOCKED	56	23	1	4	23	2026-11-17	2	\N
749	2026-11-16 20:44:00+07	LOCKED	58	23	1	4	23	2026-11-17	2	\N
750	2026-11-16 20:51:00+07	LOCKED	59	23	1	4	23	2026-11-17	2	\N
751	2026-11-16 14:19:00+07	LOCKED	3	24	3	4	24	2026-11-17	3	\N
752	2026-11-16 14:40:00+07	LOCKED	6	24	3	4	24	2026-11-17	3	\N
753	2026-11-16 15:01:00+07	LOCKED	9	24	3	4	24	2026-11-17	3	\N
754	2026-11-16 15:22:00+07	LOCKED	12	24	3	4	24	2026-11-17	3	\N
755	2026-11-16 16:11:00+07	LOCKED	19	24	3	4	24	2026-11-17	3	\N
756	2026-11-16 16:32:00+07	LOCKED	22	24	3	4	24	2026-11-17	3	\N
757	2026-11-16 16:53:00+07	LOCKED	25	24	3	5	24	2026-11-17	3	\N
758	2026-11-16 17:42:00+07	LOCKED	32	24	3	4	24	2026-11-17	3	\N
759	2026-11-16 18:03:00+07	LOCKED	35	24	3	5	24	2026-11-17	3	\N
760	2026-11-16 18:24:00+07	LOCKED	38	24	3	4	24	2026-11-17	3	\N
761	2026-11-16 18:45:00+07	LOCKED	41	24	3	4	24	2026-11-17	3	\N
762	2026-11-16 19:34:00+07	LOCKED	48	24	3	4	24	2026-11-17	3	\N
763	2026-11-16 19:55:00+07	LOCKED	51	24	3	4	24	2026-11-17	3	\N
764	2026-11-16 20:16:00+07	LOCKED	54	24	3	4	24	2026-11-17	3	\N
765	2026-11-17 14:19:00+07	LOCKED	3	25	1	4	25	2026-11-18	2	\N
766	2026-11-17 14:26:00+07	LOCKED	4	25	1	5	25	2026-11-18	2	\N
767	2026-11-17 14:40:00+07	LOCKED	6	25	1	4	25	2026-11-18	2	\N
768	2026-11-17 14:47:00+07	LOCKED	7	25	1	4	25	2026-11-18	2	\N
769	2026-11-17 14:54:00+07	LOCKED	8	25	1	4	25	2026-11-18	2	\N
770	2026-11-17 15:01:00+07	LOCKED	9	25	2	6	25	2026-11-18	2	\N
771	2026-11-17 15:08:00+07	LOCKED	10	25	1	4	25	2026-11-18	2	\N
772	2026-11-17 15:15:00+07	LOCKED	11	25	1	4	25	2026-11-18	2	\N
773	2026-11-17 15:22:00+07	LOCKED	12	25	2	6	25	2026-11-18	2	\N
774	2026-11-17 15:29:00+07	LOCKED	13	25	1	4	25	2026-11-18	2	\N
775	2026-11-17 15:36:00+07	LOCKED	14	25	1	5	25	2026-11-18	2	\N
776	2026-11-17 15:43:00+07	LOCKED	15	25	2	6	25	2026-11-18	2	\N
777	2026-11-17 15:50:00+07	LOCKED	16	25	1	4	25	2026-11-18	2	\N
778	2026-11-17 15:57:00+07	LOCKED	17	25	1	4	25	2026-11-18	2	\N
779	2026-11-17 16:11:00+07	LOCKED	19	25	1	5	25	2026-11-18	2	\N
780	2026-11-17 16:18:00+07	LOCKED	20	25	1	4	25	2026-11-18	2	\N
781	2026-11-17 16:32:00+07	LOCKED	22	25	2	6	25	2026-11-18	2	\N
782	2026-11-17 16:39:00+07	LOCKED	23	25	1	4	25	2026-11-18	2	\N
783	2026-11-17 16:46:00+07	LOCKED	24	25	1	5	25	2026-11-18	2	\N
784	2026-11-17 16:53:00+07	LOCKED	25	25	2	6	25	2026-11-18	2	\N
785	2026-11-17 17:00:00+07	LOCKED	26	25	1	4	25	2026-11-18	2	\N
786	2026-11-17 17:07:00+07	LOCKED	27	25	1	4	25	2026-11-18	2	\N
787	2026-11-17 17:14:00+07	LOCKED	28	25	2	6	25	2026-11-18	2	\N
788	2026-11-17 17:21:00+07	LOCKED	29	25	1	5	25	2026-11-18	2	\N
789	2026-11-17 17:28:00+07	LOCKED	30	25	1	4	25	2026-11-18	2	\N
790	2026-11-17 17:42:00+07	LOCKED	32	25	1	4	25	2026-11-18	2	\N
791	2026-11-17 17:49:00+07	LOCKED	33	25	1	4	25	2026-11-18	2	\N
792	2026-11-17 18:03:00+07	LOCKED	35	25	1	4	25	2026-11-18	2	\N
793	2026-11-17 18:10:00+07	LOCKED	36	25	1	4	25	2026-11-18	2	\N
794	2026-11-17 18:17:00+07	LOCKED	37	25	1	4	25	2026-11-18	2	\N
795	2026-11-17 18:24:00+07	LOCKED	38	25	2	6	25	2026-11-18	2	\N
796	2026-11-17 18:31:00+07	LOCKED	39	25	1	5	25	2026-11-18	2	\N
797	2026-11-17 18:38:00+07	LOCKED	40	25	1	4	25	2026-11-18	2	\N
798	2026-11-17 18:45:00+07	LOCKED	41	25	2	6	25	2026-11-18	2	\N
799	2026-11-17 18:52:00+07	LOCKED	42	25	1	4	25	2026-11-18	2	\N
800	2026-11-17 18:59:00+07	LOCKED	43	25	1	4	25	2026-11-18	2	\N
801	2026-11-17 19:06:00+07	LOCKED	44	25	2	6	25	2026-11-18	2	\N
802	2026-11-17 19:13:00+07	LOCKED	45	25	1	4	25	2026-11-18	2	\N
803	2026-11-17 19:20:00+07	LOCKED	46	25	1	4	25	2026-11-18	2	\N
804	2026-11-17 19:34:00+07	LOCKED	48	25	1	4	25	2026-11-18	2	\N
805	2026-11-17 19:41:00+07	LOCKED	49	25	1	5	25	2026-11-18	2	\N
806	2026-11-17 19:55:00+07	LOCKED	51	25	2	6	25	2026-11-18	2	\N
807	2026-11-17 20:02:00+07	LOCKED	52	25	1	4	25	2026-11-18	2	\N
808	2026-11-17 20:09:00+07	LOCKED	53	25	1	4	25	2026-11-18	2	\N
809	2026-11-17 20:16:00+07	LOCKED	54	25	2	6	25	2026-11-18	2	\N
810	2026-11-17 20:23:00+07	LOCKED	55	25	1	4	25	2026-11-18	2	\N
811	2026-11-17 20:30:00+07	LOCKED	56	25	1	4	25	2026-11-18	2	\N
812	2026-11-17 20:37:00+07	LOCKED	57	25	2	6	25	2026-11-18	2	\N
813	2026-11-17 20:44:00+07	LOCKED	58	25	1	4	25	2026-11-18	2	\N
814	2026-11-17 20:51:00+07	LOCKED	59	25	1	5	25	2026-11-18	2	\N
815	2026-11-17 14:12:00+07	LOCKED	2	26	3	5	26	2026-11-18	3	\N
816	2026-11-17 15:01:00+07	LOCKED	9	26	3	4	26	2026-11-18	3	\N
817	2026-11-17 15:22:00+07	LOCKED	12	26	3	5	26	2026-11-18	3	\N
818	2026-11-17 15:43:00+07	LOCKED	15	26	3	4	26	2026-11-18	3	\N
819	2026-11-17 16:04:00+07	LOCKED	18	26	3	4	26	2026-11-18	3	\N
820	2026-11-17 16:53:00+07	LOCKED	25	26	3	4	26	2026-11-18	3	\N
821	2026-11-17 17:14:00+07	LOCKED	28	26	3	4	26	2026-11-18	3	\N
822	2026-11-17 17:35:00+07	LOCKED	31	26	3	4	26	2026-11-18	3	\N
823	2026-11-17 18:24:00+07	LOCKED	38	26	3	4	26	2026-11-18	3	\N
824	2026-11-17 18:45:00+07	LOCKED	41	26	3	4	26	2026-11-18	3	\N
825	2026-11-17 19:06:00+07	LOCKED	44	26	3	4	26	2026-11-18	3	\N
826	2026-11-17 19:27:00+07	LOCKED	47	26	3	5	26	2026-11-18	3	\N
827	2026-11-17 19:55:00+07	LOCKED	51	26	3	4	26	2026-11-18	3	\N
828	2026-11-17 20:16:00+07	LOCKED	54	26	3	4	26	2026-11-18	3	\N
829	2026-11-17 20:37:00+07	LOCKED	57	26	3	5	26	2026-11-18	3	\N
830	2026-11-18 14:12:00+07	LOCKED	2	27	1	4	27	2026-11-19	2	\N
831	2026-11-18 14:19:00+07	LOCKED	3	27	1	4	27	2026-11-19	2	\N
832	2026-11-18 14:26:00+07	LOCKED	4	27	1	4	27	2026-11-19	2	\N
833	2026-11-18 14:33:00+07	LOCKED	5	27	1	4	27	2026-11-19	2	\N
834	2026-11-18 14:40:00+07	LOCKED	6	27	1	5	27	2026-11-19	2	\N
835	2026-11-18 14:47:00+07	LOCKED	7	27	1	4	27	2026-11-19	2	\N
836	2026-11-18 15:01:00+07	LOCKED	9	27	1	4	27	2026-11-19	2	\N
837	2026-11-18 15:08:00+07	LOCKED	10	27	1	4	27	2026-11-19	2	\N
838	2026-11-18 15:22:00+07	LOCKED	12	27	1	4	27	2026-11-19	2	\N
839	2026-11-18 15:29:00+07	LOCKED	13	27	1	4	27	2026-11-19	2	\N
840	2026-11-18 15:36:00+07	LOCKED	14	27	1	4	27	2026-11-19	2	\N
841	2026-11-18 15:43:00+07	LOCKED	15	27	1	4	27	2026-11-19	2	\N
842	2026-11-18 15:50:00+07	LOCKED	16	27	1	5	27	2026-11-19	2	\N
843	2026-11-18 15:57:00+07	LOCKED	17	27	1	4	27	2026-11-19	2	\N
844	2026-11-18 16:04:00+07	LOCKED	18	27	1	4	27	2026-11-19	2	\N
845	2026-11-18 16:11:00+07	LOCKED	19	27	1	4	27	2026-11-19	2	\N
846	2026-11-18 16:18:00+07	LOCKED	20	27	1	4	27	2026-11-19	2	\N
847	2026-11-18 16:25:00+07	LOCKED	21	27	1	5	27	2026-11-19	2	\N
848	2026-11-18 16:32:00+07	LOCKED	22	27	1	4	27	2026-11-19	2	\N
849	2026-11-18 16:39:00+07	LOCKED	23	27	1	4	27	2026-11-19	2	\N
850	2026-11-18 16:53:00+07	LOCKED	25	27	1	4	27	2026-11-19	2	\N
851	2026-11-18 17:00:00+07	LOCKED	26	27	1	5	27	2026-11-19	2	\N
852	2026-11-18 17:14:00+07	LOCKED	28	27	1	4	27	2026-11-19	2	\N
853	2026-11-18 17:21:00+07	LOCKED	29	27	1	4	27	2026-11-19	2	\N
854	2026-11-18 17:28:00+07	LOCKED	30	27	1	4	27	2026-11-19	2	\N
855	2026-11-18 17:35:00+07	LOCKED	31	27	1	5	27	2026-11-19	2	\N
856	2026-11-18 17:42:00+07	LOCKED	32	27	1	4	27	2026-11-19	2	\N
857	2026-11-18 17:49:00+07	LOCKED	33	27	1	4	27	2026-11-19	2	\N
858	2026-11-18 17:56:00+07	LOCKED	34	27	1	4	27	2026-11-19	2	\N
859	2026-11-18 18:03:00+07	LOCKED	35	27	1	4	27	2026-11-19	2	\N
860	2026-11-18 18:10:00+07	LOCKED	36	27	1	5	27	2026-11-19	2	\N
861	2026-11-18 18:24:00+07	LOCKED	38	27	1	4	27	2026-11-19	2	\N
862	2026-11-18 18:31:00+07	LOCKED	39	27	1	4	27	2026-11-19	2	\N
863	2026-11-18 18:45:00+07	LOCKED	41	27	1	5	27	2026-11-19	2	\N
864	2026-11-18 18:52:00+07	LOCKED	42	27	1	4	27	2026-11-19	2	\N
865	2026-11-18 18:59:00+07	LOCKED	43	27	1	4	27	2026-11-19	2	\N
866	2026-11-18 19:06:00+07	LOCKED	44	27	1	4	27	2026-11-19	2	\N
867	2026-11-18 19:13:00+07	LOCKED	45	27	1	4	27	2026-11-19	2	\N
868	2026-11-18 19:20:00+07	LOCKED	46	27	1	5	27	2026-11-19	2	\N
869	2026-11-18 19:27:00+07	LOCKED	47	27	1	4	27	2026-11-19	2	\N
870	2026-11-18 19:34:00+07	LOCKED	48	27	1	4	27	2026-11-19	2	\N
871	2026-11-18 19:41:00+07	LOCKED	49	27	1	4	27	2026-11-19	2	\N
872	2026-11-18 19:55:00+07	LOCKED	51	27	1	5	27	2026-11-19	2	\N
873	2026-11-18 20:02:00+07	LOCKED	52	27	1	4	27	2026-11-19	2	\N
874	2026-11-18 20:16:00+07	LOCKED	54	27	1	4	27	2026-11-19	2	\N
875	2026-11-18 20:23:00+07	LOCKED	55	27	1	4	27	2026-11-19	2	\N
876	2026-11-18 20:37:00+07	LOCKED	57	27	1	4	27	2026-11-19	2	\N
877	2026-11-18 20:44:00+07	LOCKED	58	27	1	4	27	2026-11-19	2	\N
878	2026-11-18 20:51:00+07	LOCKED	59	27	1	4	27	2026-11-19	2	\N
879	2026-11-18 14:12:00+07	LOCKED	2	28	3	4	28	2026-11-19	3	\N
880	2026-11-18 14:33:00+07	LOCKED	5	28	3	4	28	2026-11-19	3	\N
881	2026-11-18 14:54:00+07	LOCKED	8	28	3	4	28	2026-11-19	3	\N
882	2026-11-18 15:43:00+07	LOCKED	15	28	3	4	28	2026-11-19	3	\N
883	2026-11-18 16:04:00+07	LOCKED	18	28	3	4	28	2026-11-19	3	\N
884	2026-11-18 16:25:00+07	LOCKED	21	28	3	4	28	2026-11-19	3	\N
885	2026-11-18 16:46:00+07	LOCKED	24	28	3	5	28	2026-11-19	3	\N
886	2026-11-18 17:14:00+07	LOCKED	28	28	3	4	28	2026-11-19	3	\N
887	2026-11-18 17:35:00+07	LOCKED	31	28	3	4	28	2026-11-19	3	\N
888	2026-11-18 17:56:00+07	LOCKED	34	28	3	5	28	2026-11-19	3	\N
889	2026-11-18 18:17:00+07	LOCKED	37	28	3	4	28	2026-11-19	3	\N
890	2026-11-18 19:06:00+07	LOCKED	44	28	3	5	28	2026-11-19	3	\N
891	2026-11-18 19:27:00+07	LOCKED	47	28	3	4	28	2026-11-19	3	\N
892	2026-11-18 19:48:00+07	LOCKED	50	28	3	4	28	2026-11-19	3	\N
893	2026-11-18 20:37:00+07	LOCKED	57	28	3	4	28	2026-11-19	3	\N
894	2026-11-19 14:12:00+07	LOCKED	2	29	1	4	29	2026-11-20	2	\N
895	2026-11-19 14:19:00+07	LOCKED	3	29	1	5	29	2026-11-20	2	\N
896	2026-11-19 14:33:00+07	LOCKED	5	29	2	6	29	2026-11-20	2	\N
897	2026-11-19 14:40:00+07	LOCKED	6	29	1	4	29	2026-11-20	2	\N
898	2026-11-19 14:47:00+07	LOCKED	7	29	1	4	29	2026-11-20	2	\N
899	2026-11-19 14:54:00+07	LOCKED	8	29	2	6	29	2026-11-20	2	\N
900	2026-11-19 15:01:00+07	LOCKED	9	29	1	4	29	2026-11-20	2	\N
901	2026-11-19 15:08:00+07	LOCKED	10	29	1	4	29	2026-11-20	2	\N
902	2026-11-19 15:15:00+07	LOCKED	11	29	2	6	29	2026-11-20	2	\N
903	2026-11-19 15:22:00+07	LOCKED	12	29	1	4	29	2026-11-20	2	\N
904	2026-11-19 15:29:00+07	LOCKED	13	29	1	5	29	2026-11-20	2	\N
905	2026-11-19 15:43:00+07	LOCKED	15	29	1	4	29	2026-11-20	2	\N
906	2026-11-19 15:50:00+07	LOCKED	16	29	1	4	29	2026-11-20	2	\N
907	2026-11-19 16:04:00+07	LOCKED	18	29	1	5	29	2026-11-20	2	\N
908	2026-11-19 16:11:00+07	LOCKED	19	29	1	4	29	2026-11-20	2	\N
909	2026-11-19 16:18:00+07	LOCKED	20	29	1	4	29	2026-11-20	2	\N
910	2026-11-19 16:25:00+07	LOCKED	21	29	2	6	29	2026-11-20	2	\N
911	2026-11-19 16:32:00+07	LOCKED	22	29	1	4	29	2026-11-20	2	\N
912	2026-11-19 16:39:00+07	LOCKED	23	29	1	5	29	2026-11-20	2	\N
913	2026-11-19 16:46:00+07	LOCKED	24	29	2	6	29	2026-11-20	2	\N
914	2026-11-19 16:53:00+07	LOCKED	25	29	1	4	29	2026-11-20	2	\N
915	2026-11-19 17:00:00+07	LOCKED	26	29	1	4	29	2026-11-20	2	\N
916	2026-11-19 17:14:00+07	LOCKED	28	29	1	5	29	2026-11-20	2	\N
917	2026-11-19 17:21:00+07	LOCKED	29	29	1	4	29	2026-11-20	2	\N
918	2026-11-19 17:35:00+07	LOCKED	31	29	1	4	29	2026-11-20	2	\N
919	2026-11-19 17:42:00+07	LOCKED	32	29	1	4	29	2026-11-20	2	\N
920	2026-11-19 17:56:00+07	LOCKED	34	29	2	6	29	2026-11-20	2	\N
921	2026-11-19 18:03:00+07	LOCKED	35	29	1	4	29	2026-11-20	2	\N
922	2026-11-19 18:10:00+07	LOCKED	36	29	1	4	29	2026-11-20	2	\N
923	2026-11-19 18:17:00+07	LOCKED	37	29	2	6	29	2026-11-20	2	\N
924	2026-11-19 18:24:00+07	LOCKED	38	29	1	5	29	2026-11-20	2	\N
925	2026-11-19 18:31:00+07	LOCKED	39	29	1	4	29	2026-11-20	2	\N
926	2026-11-19 18:38:00+07	LOCKED	40	29	2	6	29	2026-11-20	2	\N
927	2026-11-19 18:45:00+07	LOCKED	41	29	1	4	29	2026-11-20	2	\N
928	2026-11-19 18:52:00+07	LOCKED	42	29	1	4	29	2026-11-20	2	\N
929	2026-11-19 19:06:00+07	LOCKED	44	29	1	4	29	2026-11-20	2	\N
930	2026-11-19 19:13:00+07	LOCKED	45	29	1	4	29	2026-11-20	2	\N
931	2026-11-19 19:27:00+07	LOCKED	47	29	2	6	29	2026-11-20	2	\N
932	2026-11-19 19:34:00+07	LOCKED	48	29	1	5	29	2026-11-20	2	\N
933	2026-11-19 19:41:00+07	LOCKED	49	29	1	4	29	2026-11-20	2	\N
934	2026-11-19 19:48:00+07	LOCKED	50	29	2	6	29	2026-11-20	2	\N
935	2026-11-19 19:55:00+07	LOCKED	51	29	1	4	29	2026-11-20	2	\N
936	2026-11-19 20:02:00+07	LOCKED	52	29	1	4	29	2026-11-20	2	\N
937	2026-11-19 20:09:00+07	LOCKED	53	29	2	6	29	2026-11-20	2	\N
938	2026-11-19 20:16:00+07	LOCKED	54	29	1	4	29	2026-11-20	2	\N
939	2026-11-19 20:23:00+07	LOCKED	55	29	1	4	29	2026-11-20	2	\N
940	2026-11-19 20:37:00+07	LOCKED	57	29	1	4	29	2026-11-20	2	\N
941	2026-11-19 20:44:00+07	LOCKED	58	29	1	5	29	2026-11-20	2	\N
942	2026-11-19 14:33:00+07	LOCKED	5	30	3	4	30	2026-11-20	3	\N
943	2026-11-19 14:54:00+07	LOCKED	8	30	3	4	30	2026-11-20	3	\N
944	2026-11-19 15:15:00+07	LOCKED	11	30	3	5	30	2026-11-20	3	\N
945	2026-11-19 15:36:00+07	LOCKED	14	30	3	4	30	2026-11-20	3	\N
946	2026-11-19 16:25:00+07	LOCKED	21	30	3	5	30	2026-11-20	3	\N
947	2026-11-19 16:46:00+07	LOCKED	24	30	3	4	30	2026-11-20	3	\N
948	2026-11-19 17:07:00+07	LOCKED	27	30	3	4	30	2026-11-20	3	\N
949	2026-11-19 17:56:00+07	LOCKED	34	30	3	4	30	2026-11-20	3	\N
950	2026-11-19 18:17:00+07	LOCKED	37	30	3	4	30	2026-11-20	3	\N
951	2026-11-19 18:38:00+07	LOCKED	40	30	3	4	30	2026-11-20	3	\N
952	2026-11-19 18:59:00+07	LOCKED	43	30	3	4	30	2026-11-20	3	\N
953	2026-11-19 19:48:00+07	LOCKED	50	30	3	4	30	2026-11-20	3	\N
954	2026-11-19 20:09:00+07	LOCKED	53	30	3	4	30	2026-11-20	3	\N
955	2026-11-19 20:30:00+07	LOCKED	56	30	3	5	30	2026-11-20	3	\N
956	2026-11-22 14:19:00+07	LOCKED	3	31	1	5	31	2026-11-23	2	\N
957	2026-11-22 14:26:00+07	LOCKED	4	31	1	4	31	2026-11-23	2	\N
958	2026-11-22 14:33:00+07	LOCKED	5	31	1	4	31	2026-11-23	2	\N
959	2026-11-22 14:40:00+07	LOCKED	6	31	2	6	31	2026-11-23	2	\N
960	2026-11-22 14:47:00+07	LOCKED	7	31	1	4	31	2026-11-23	2	\N
961	2026-11-22 14:54:00+07	LOCKED	8	31	1	5	31	2026-11-23	2	\N
962	2026-11-22 15:01:00+07	LOCKED	9	31	2	6	31	2026-11-23	2	\N
963	2026-11-22 15:08:00+07	LOCKED	10	31	1	4	31	2026-11-23	2	\N
964	2026-11-22 15:15:00+07	LOCKED	11	31	1	4	31	2026-11-23	2	\N
965	2026-11-22 15:29:00+07	LOCKED	13	31	1	5	31	2026-11-23	2	\N
966	2026-11-22 15:36:00+07	LOCKED	14	31	1	4	31	2026-11-23	2	\N
967	2026-11-22 15:50:00+07	LOCKED	16	31	1	4	31	2026-11-23	2	\N
968	2026-11-22 15:57:00+07	LOCKED	17	31	1	4	31	2026-11-23	2	\N
969	2026-11-22 16:11:00+07	LOCKED	19	31	2	6	31	2026-11-23	2	\N
970	2026-11-22 16:18:00+07	LOCKED	20	31	1	4	31	2026-11-23	2	\N
971	2026-11-22 16:25:00+07	LOCKED	21	31	1	4	31	2026-11-23	2	\N
972	2026-11-22 16:32:00+07	LOCKED	22	31	2	6	31	2026-11-23	2	\N
973	2026-11-22 16:39:00+07	LOCKED	23	31	1	5	31	2026-11-23	2	\N
974	2026-11-22 16:46:00+07	LOCKED	24	31	1	4	31	2026-11-23	2	\N
975	2026-11-22 16:53:00+07	LOCKED	25	31	2	6	31	2026-11-23	2	\N
976	2026-11-22 17:00:00+07	LOCKED	26	31	1	4	31	2026-11-23	2	\N
977	2026-11-22 17:07:00+07	LOCKED	27	31	1	4	31	2026-11-23	2	\N
978	2026-11-22 17:21:00+07	LOCKED	29	31	1	4	31	2026-11-23	2	\N
979	2026-11-22 17:28:00+07	LOCKED	30	31	1	4	31	2026-11-23	2	\N
980	2026-11-22 17:42:00+07	LOCKED	32	31	2	6	31	2026-11-23	2	\N
981	2026-11-22 17:49:00+07	LOCKED	33	31	1	5	31	2026-11-23	2	\N
982	2026-11-22 17:56:00+07	LOCKED	34	31	1	4	31	2026-11-23	2	\N
983	2026-11-22 18:03:00+07	LOCKED	35	31	2	6	31	2026-11-23	2	\N
984	2026-11-22 18:10:00+07	LOCKED	36	31	1	4	31	2026-11-23	2	\N
985	2026-11-22 18:17:00+07	LOCKED	37	31	1	4	31	2026-11-23	2	\N
986	2026-11-22 18:24:00+07	LOCKED	38	31	2	6	31	2026-11-23	2	\N
987	2026-11-22 18:31:00+07	LOCKED	39	31	1	4	31	2026-11-23	2	\N
988	2026-11-22 18:38:00+07	LOCKED	40	31	1	4	31	2026-11-23	2	\N
989	2026-11-22 18:52:00+07	LOCKED	42	31	1	4	31	2026-11-23	2	\N
990	2026-11-22 18:59:00+07	LOCKED	43	31	1	5	31	2026-11-23	2	\N
991	2026-11-22 19:13:00+07	LOCKED	45	31	1	4	31	2026-11-23	2	\N
992	2026-11-22 19:20:00+07	LOCKED	46	31	1	4	31	2026-11-23	2	\N
993	2026-11-22 19:27:00+07	LOCKED	47	31	1	4	31	2026-11-23	2	\N
994	2026-11-22 19:34:00+07	LOCKED	48	31	2	6	31	2026-11-23	2	\N
995	2026-11-22 19:41:00+07	LOCKED	49	31	1	4	31	2026-11-23	2	\N
996	2026-11-22 19:48:00+07	LOCKED	50	31	1	4	31	2026-11-23	2	\N
997	2026-11-22 19:55:00+07	LOCKED	51	31	2	6	31	2026-11-23	2	\N
998	2026-11-22 20:02:00+07	LOCKED	52	31	1	4	31	2026-11-23	2	\N
999	2026-11-22 20:09:00+07	LOCKED	53	31	1	5	31	2026-11-23	2	\N
1000	2026-11-22 20:16:00+07	LOCKED	54	31	2	6	31	2026-11-23	2	\N
1001	2026-11-22 20:23:00+07	LOCKED	55	31	1	4	31	2026-11-23	2	\N
1002	2026-11-22 20:30:00+07	LOCKED	56	31	1	4	31	2026-11-23	2	\N
1003	2026-11-22 20:44:00+07	LOCKED	58	31	1	5	31	2026-11-23	2	\N
1004	2026-11-22 20:51:00+07	LOCKED	59	31	1	4	31	2026-11-23	2	\N
1005	2026-11-22 14:40:00+07	LOCKED	6	32	3	5	32	2026-11-23	3	\N
1006	2026-11-22 15:01:00+07	LOCKED	9	32	3	4	32	2026-11-23	3	\N
1007	2026-11-22 15:22:00+07	LOCKED	12	32	3	4	32	2026-11-23	3	\N
1008	2026-11-22 16:11:00+07	LOCKED	19	32	3	4	32	2026-11-23	3	\N
1009	2026-11-22 16:32:00+07	LOCKED	22	32	3	4	32	2026-11-23	3	\N
1010	2026-11-22 16:53:00+07	LOCKED	25	32	3	4	32	2026-11-23	3	\N
1011	2026-11-22 17:14:00+07	LOCKED	28	32	3	4	32	2026-11-23	3	\N
1012	2026-11-22 18:03:00+07	LOCKED	35	32	3	4	32	2026-11-23	3	\N
1013	2026-11-22 18:24:00+07	LOCKED	38	32	3	4	32	2026-11-23	3	\N
1014	2026-11-22 18:45:00+07	LOCKED	41	32	3	5	32	2026-11-23	3	\N
1015	2026-11-22 19:34:00+07	LOCKED	48	32	3	4	32	2026-11-23	3	\N
1016	2026-11-22 19:55:00+07	LOCKED	51	32	3	5	32	2026-11-23	3	\N
1017	2026-11-22 20:16:00+07	LOCKED	54	32	3	4	32	2026-11-23	3	\N
1018	2026-11-22 20:37:00+07	LOCKED	57	32	3	4	32	2026-11-23	3	\N
1019	2026-11-23 14:12:00+07	LOCKED	2	33	1	4	33	2026-11-24	2	\N
1020	2026-11-23 14:19:00+07	LOCKED	3	33	1	4	33	2026-11-24	2	\N
1021	2026-11-23 14:26:00+07	LOCKED	4	33	1	4	33	2026-11-24	2	\N
1022	2026-11-23 14:40:00+07	LOCKED	6	33	1	4	33	2026-11-24	2	\N
1023	2026-11-23 14:47:00+07	LOCKED	7	33	1	4	33	2026-11-24	2	\N
1024	2026-11-23 15:01:00+07	LOCKED	9	33	1	4	33	2026-11-24	2	\N
1025	2026-11-23 15:08:00+07	LOCKED	10	33	1	5	33	2026-11-24	2	\N
1026	2026-11-23 15:15:00+07	LOCKED	11	33	1	4	33	2026-11-24	2	\N
1027	2026-11-23 15:22:00+07	LOCKED	12	33	1	4	33	2026-11-24	2	\N
1028	2026-11-23 15:29:00+07	LOCKED	13	33	1	4	33	2026-11-24	2	\N
1029	2026-11-23 15:36:00+07	LOCKED	14	33	1	4	33	2026-11-24	2	\N
1030	2026-11-23 15:43:00+07	LOCKED	15	33	1	5	33	2026-11-24	2	\N
1031	2026-11-23 15:50:00+07	LOCKED	16	33	1	4	33	2026-11-24	2	\N
1032	2026-11-23 15:57:00+07	LOCKED	17	33	1	4	33	2026-11-24	2	\N
1033	2026-11-23 16:11:00+07	LOCKED	19	33	1	4	33	2026-11-24	2	\N
1034	2026-11-23 16:18:00+07	LOCKED	20	33	1	5	33	2026-11-24	2	\N
1035	2026-11-23 16:32:00+07	LOCKED	22	33	1	4	33	2026-11-24	2	\N
1036	2026-11-23 16:39:00+07	LOCKED	23	33	1	4	33	2026-11-24	2	\N
1037	2026-11-23 16:46:00+07	LOCKED	24	33	1	4	33	2026-11-24	2	\N
1038	2026-11-23 16:53:00+07	LOCKED	25	33	1	5	33	2026-11-24	2	\N
1039	2026-11-23 17:00:00+07	LOCKED	26	33	1	4	33	2026-11-24	2	\N
1040	2026-11-23 17:07:00+07	LOCKED	27	33	1	4	33	2026-11-24	2	\N
1041	2026-11-23 17:14:00+07	LOCKED	28	33	1	4	33	2026-11-24	2	\N
1042	2026-11-23 17:21:00+07	LOCKED	29	33	1	4	33	2026-11-24	2	\N
1043	2026-11-23 17:28:00+07	LOCKED	30	33	1	5	33	2026-11-24	2	\N
1044	2026-11-23 17:35:00+07	LOCKED	31	33	1	4	33	2026-11-24	2	\N
1045	2026-11-23 17:42:00+07	LOCKED	32	33	1	4	33	2026-11-24	2	\N
1046	2026-11-23 17:49:00+07	LOCKED	33	33	1	4	33	2026-11-24	2	\N
1047	2026-11-23 18:03:00+07	LOCKED	35	33	1	5	33	2026-11-24	2	\N
1048	2026-11-23 18:10:00+07	LOCKED	36	33	1	4	33	2026-11-24	2	\N
1049	2026-11-23 18:24:00+07	LOCKED	38	33	1	4	33	2026-11-24	2	\N
1050	2026-11-23 18:31:00+07	LOCKED	39	33	1	4	33	2026-11-24	2	\N
1051	2026-11-23 18:38:00+07	LOCKED	40	33	1	5	33	2026-11-24	2	\N
1052	2026-11-23 18:45:00+07	LOCKED	41	33	1	4	33	2026-11-24	2	\N
1053	2026-11-23 18:52:00+07	LOCKED	42	33	1	4	33	2026-11-24	2	\N
1054	2026-11-23 18:59:00+07	LOCKED	43	33	1	4	33	2026-11-24	2	\N
1055	2026-11-23 19:06:00+07	LOCKED	44	33	1	4	33	2026-11-24	2	\N
1056	2026-11-23 19:13:00+07	LOCKED	45	33	1	5	33	2026-11-24	2	\N
1057	2026-11-23 19:20:00+07	LOCKED	46	33	1	4	33	2026-11-24	2	\N
1058	2026-11-23 19:34:00+07	LOCKED	48	33	1	4	33	2026-11-24	2	\N
1059	2026-11-23 19:41:00+07	LOCKED	49	33	1	4	33	2026-11-24	2	\N
1060	2026-11-23 19:55:00+07	LOCKED	51	33	1	4	33	2026-11-24	2	\N
1061	2026-11-23 20:02:00+07	LOCKED	52	33	1	4	33	2026-11-24	2	\N
1062	2026-11-23 20:09:00+07	LOCKED	53	33	1	4	33	2026-11-24	2	\N
1063	2026-11-23 20:16:00+07	LOCKED	54	33	1	4	33	2026-11-24	2	\N
1064	2026-11-23 20:23:00+07	LOCKED	55	33	1	5	33	2026-11-24	2	\N
1065	2026-11-23 20:30:00+07	LOCKED	56	33	1	4	33	2026-11-24	2	\N
1066	2026-11-23 20:37:00+07	LOCKED	57	33	1	4	33	2026-11-24	2	\N
1067	2026-11-23 20:44:00+07	LOCKED	58	33	1	4	33	2026-11-24	2	\N
1068	2026-11-23 20:51:00+07	LOCKED	59	33	1	4	33	2026-11-24	2	\N
1069	2026-11-23 14:12:00+07	LOCKED	2	34	3	4	34	2026-11-24	3	\N
1070	2026-11-23 14:33:00+07	LOCKED	5	34	3	4	34	2026-11-24	3	\N
1071	2026-11-23 15:22:00+07	LOCKED	12	34	3	4	34	2026-11-24	3	\N
1072	2026-11-23 15:43:00+07	LOCKED	15	34	3	4	34	2026-11-24	3	\N
1073	2026-11-23 16:04:00+07	LOCKED	18	34	3	5	34	2026-11-24	3	\N
1074	2026-11-23 16:53:00+07	LOCKED	25	34	3	4	34	2026-11-24	3	\N
1075	2026-11-23 17:14:00+07	LOCKED	28	34	3	5	34	2026-11-24	3	\N
1076	2026-11-23 17:35:00+07	LOCKED	31	34	3	4	34	2026-11-24	3	\N
1077	2026-11-23 17:56:00+07	LOCKED	34	34	3	4	34	2026-11-24	3	\N
1078	2026-11-23 18:45:00+07	LOCKED	41	34	3	4	34	2026-11-24	3	\N
1079	2026-11-23 19:06:00+07	LOCKED	44	34	3	4	34	2026-11-24	3	\N
1080	2026-11-23 19:27:00+07	LOCKED	47	34	3	4	34	2026-11-24	3	\N
1081	2026-11-23 20:16:00+07	LOCKED	54	34	3	4	34	2026-11-24	3	\N
1082	2026-11-23 20:37:00+07	LOCKED	57	34	3	4	34	2026-11-24	3	\N
1083	2026-11-24 14:12:00+07	LOCKED	2	35	2	6	35	2026-11-25	2	\N
1084	2026-11-24 14:19:00+07	LOCKED	3	35	1	4	35	2026-11-25	2	\N
1085	2026-11-24 14:26:00+07	LOCKED	4	35	1	4	35	2026-11-25	2	\N
1086	2026-11-24 14:33:00+07	LOCKED	5	35	2	6	35	2026-11-25	2	\N
1087	2026-11-24 14:40:00+07	LOCKED	6	35	1	4	35	2026-11-25	2	\N
1088	2026-11-24 14:47:00+07	LOCKED	7	35	1	5	35	2026-11-25	2	\N
1089	2026-11-24 14:54:00+07	LOCKED	8	35	2	6	35	2026-11-25	2	\N
1090	2026-11-24 15:01:00+07	LOCKED	9	35	1	4	35	2026-11-25	2	\N
1091	2026-11-24 15:08:00+07	LOCKED	10	35	1	4	35	2026-11-25	2	\N
1092	2026-11-24 15:22:00+07	LOCKED	12	35	1	5	35	2026-11-25	2	\N
1093	2026-11-24 15:29:00+07	LOCKED	13	35	1	4	35	2026-11-25	2	\N
1094	2026-11-24 15:43:00+07	LOCKED	15	35	2	6	35	2026-11-25	2	\N
1095	2026-11-24 15:50:00+07	LOCKED	16	35	1	4	35	2026-11-25	2	\N
1096	2026-11-24 15:57:00+07	LOCKED	17	35	1	5	35	2026-11-25	2	\N
1097	2026-11-24 16:04:00+07	LOCKED	18	35	2	6	35	2026-11-25	2	\N
1098	2026-11-24 16:11:00+07	LOCKED	19	35	1	4	35	2026-11-25	2	\N
1099	2026-11-24 16:18:00+07	LOCKED	20	35	1	4	35	2026-11-25	2	\N
1100	2026-11-24 16:25:00+07	LOCKED	21	35	2	6	35	2026-11-25	2	\N
1101	2026-11-24 16:32:00+07	LOCKED	22	35	1	5	35	2026-11-25	2	\N
1102	2026-11-24 16:39:00+07	LOCKED	23	35	1	4	35	2026-11-25	2	\N
1103	2026-11-24 16:53:00+07	LOCKED	25	35	1	4	35	2026-11-25	2	\N
1104	2026-11-24 17:00:00+07	LOCKED	26	35	1	4	35	2026-11-25	2	\N
1105	2026-11-24 17:14:00+07	LOCKED	28	35	1	4	35	2026-11-25	2	\N
1106	2026-11-24 17:21:00+07	LOCKED	29	35	1	4	35	2026-11-25	2	\N
1107	2026-11-24 17:28:00+07	LOCKED	30	35	1	4	35	2026-11-25	2	\N
1108	2026-11-24 17:35:00+07	LOCKED	31	35	2	6	35	2026-11-25	2	\N
1109	2026-11-24 17:42:00+07	LOCKED	32	35	1	5	35	2026-11-25	2	\N
1110	2026-11-24 17:49:00+07	LOCKED	33	35	1	4	35	2026-11-25	2	\N
1111	2026-11-24 17:56:00+07	LOCKED	34	35	2	6	35	2026-11-25	2	\N
1112	2026-11-24 18:03:00+07	LOCKED	35	35	1	4	35	2026-11-25	2	\N
1113	2026-11-24 18:10:00+07	LOCKED	36	35	1	4	35	2026-11-25	2	\N
1114	2026-11-24 18:17:00+07	LOCKED	37	35	2	6	35	2026-11-25	2	\N
1115	2026-11-24 18:24:00+07	LOCKED	38	35	1	4	35	2026-11-25	2	\N
1116	2026-11-24 18:31:00+07	LOCKED	39	35	1	4	35	2026-11-25	2	\N
1117	2026-11-24 18:45:00+07	LOCKED	41	35	1	4	35	2026-11-25	2	\N
1118	2026-11-24 18:52:00+07	LOCKED	42	35	1	5	35	2026-11-25	2	\N
1119	2026-11-24 19:06:00+07	LOCKED	44	35	2	6	35	2026-11-25	2	\N
1120	2026-11-24 19:13:00+07	LOCKED	45	35	1	4	35	2026-11-25	2	\N
1121	2026-11-24 19:20:00+07	LOCKED	46	35	1	4	35	2026-11-25	2	\N
1122	2026-11-24 19:27:00+07	LOCKED	47	35	2	6	35	2026-11-25	2	\N
1123	2026-11-24 19:34:00+07	LOCKED	48	35	1	4	35	2026-11-25	2	\N
1124	2026-11-24 19:41:00+07	LOCKED	49	35	1	4	35	2026-11-25	2	\N
1125	2026-11-24 19:48:00+07	LOCKED	50	35	2	6	35	2026-11-25	2	\N
1126	2026-11-24 19:55:00+07	LOCKED	51	35	1	4	35	2026-11-25	2	\N
1127	2026-11-24 20:02:00+07	LOCKED	52	35	1	5	35	2026-11-25	2	\N
1128	2026-11-24 20:16:00+07	LOCKED	54	35	1	4	35	2026-11-25	2	\N
1129	2026-11-24 20:23:00+07	LOCKED	55	35	1	4	35	2026-11-25	2	\N
1130	2026-11-24 20:37:00+07	LOCKED	57	35	1	5	35	2026-11-25	2	\N
1131	2026-11-24 20:44:00+07	LOCKED	58	35	1	4	35	2026-11-25	2	\N
1132	2026-11-24 20:51:00+07	LOCKED	59	35	1	4	35	2026-11-25	2	\N
1133	2026-11-24 14:12:00+07	LOCKED	2	36	3	4	36	2026-11-25	3	\N
1134	2026-11-24 14:33:00+07	LOCKED	5	36	3	5	36	2026-11-25	3	\N
1135	2026-11-24 14:54:00+07	LOCKED	8	36	3	4	36	2026-11-25	3	\N
1136	2026-11-24 15:15:00+07	LOCKED	11	36	3	4	36	2026-11-25	3	\N
1137	2026-11-24 16:04:00+07	LOCKED	18	36	3	4	36	2026-11-25	3	\N
1138	2026-11-24 16:25:00+07	LOCKED	21	36	3	4	36	2026-11-25	3	\N
1139	2026-11-24 16:46:00+07	LOCKED	24	36	3	4	36	2026-11-25	3	\N
1140	2026-11-24 17:35:00+07	LOCKED	31	36	3	4	36	2026-11-25	3	\N
1141	2026-11-24 17:56:00+07	LOCKED	34	36	3	4	36	2026-11-25	3	\N
1142	2026-11-24 18:17:00+07	LOCKED	37	36	3	4	36	2026-11-25	3	\N
1143	2026-11-24 18:38:00+07	LOCKED	40	36	3	5	36	2026-11-25	3	\N
1144	2026-11-24 19:06:00+07	LOCKED	44	36	3	4	36	2026-11-25	3	\N
1145	2026-11-24 19:27:00+07	LOCKED	47	36	3	4	36	2026-11-25	3	\N
1146	2026-11-24 19:48:00+07	LOCKED	50	36	3	5	36	2026-11-25	3	\N
1147	2026-11-24 20:09:00+07	LOCKED	53	36	3	4	36	2026-11-25	3	\N
1148	2026-11-25 14:12:00+07	LOCKED	2	37	1	4	37	2026-11-26	2	\N
1149	2026-11-25 14:19:00+07	LOCKED	3	37	1	4	37	2026-11-26	2	\N
1150	2026-11-25 14:33:00+07	LOCKED	5	37	1	4	37	2026-11-26	2	\N
1151	2026-11-25 14:40:00+07	LOCKED	6	37	1	4	37	2026-11-26	2	\N
1152	2026-11-25 14:47:00+07	LOCKED	7	37	1	4	37	2026-11-26	2	\N
1153	2026-11-25 14:54:00+07	LOCKED	8	37	1	4	37	2026-11-26	2	\N
1154	2026-11-25 15:01:00+07	LOCKED	9	37	1	5	37	2026-11-26	2	\N
1155	2026-11-25 15:08:00+07	LOCKED	10	37	1	4	37	2026-11-26	2	\N
1156	2026-11-25 15:15:00+07	LOCKED	11	37	1	4	37	2026-11-26	2	\N
1157	2026-11-25 15:22:00+07	LOCKED	12	37	1	4	37	2026-11-26	2	\N
1158	2026-11-25 15:29:00+07	LOCKED	13	37	1	4	37	2026-11-26	2	\N
1159	2026-11-25 15:36:00+07	LOCKED	14	37	1	5	37	2026-11-26	2	\N
1160	2026-11-25 15:43:00+07	LOCKED	15	37	1	4	37	2026-11-26	2	\N
1161	2026-11-25 15:50:00+07	LOCKED	16	37	1	4	37	2026-11-26	2	\N
1162	2026-11-25 16:04:00+07	LOCKED	18	37	1	4	37	2026-11-26	2	\N
1163	2026-11-25 16:11:00+07	LOCKED	19	37	1	5	37	2026-11-26	2	\N
1164	2026-11-25 16:25:00+07	LOCKED	21	37	1	4	37	2026-11-26	2	\N
1165	2026-11-25 16:32:00+07	LOCKED	22	37	1	4	37	2026-11-26	2	\N
1166	2026-11-25 16:39:00+07	LOCKED	23	37	1	4	37	2026-11-26	2	\N
1167	2026-11-25 16:46:00+07	LOCKED	24	37	1	5	37	2026-11-26	2	\N
1168	2026-11-25 16:53:00+07	LOCKED	25	37	1	4	37	2026-11-26	2	\N
1169	2026-11-25 17:00:00+07	LOCKED	26	37	1	4	37	2026-11-26	2	\N
1170	2026-11-25 17:07:00+07	LOCKED	27	37	1	4	37	2026-11-26	2	\N
1171	2026-11-25 17:14:00+07	LOCKED	28	37	1	4	37	2026-11-26	2	\N
1172	2026-11-25 17:21:00+07	LOCKED	29	37	1	5	37	2026-11-26	2	\N
1173	2026-11-25 17:35:00+07	LOCKED	31	37	1	4	37	2026-11-26	2	\N
1174	2026-11-25 17:42:00+07	LOCKED	32	37	1	4	37	2026-11-26	2	\N
1175	2026-11-25 17:56:00+07	LOCKED	34	37	1	5	37	2026-11-26	2	\N
1176	2026-11-25 18:03:00+07	LOCKED	35	37	1	4	37	2026-11-26	2	\N
1177	2026-11-25 18:10:00+07	LOCKED	36	37	1	4	37	2026-11-26	2	\N
1178	2026-11-25 18:17:00+07	LOCKED	37	37	1	4	37	2026-11-26	2	\N
1179	2026-11-25 18:24:00+07	LOCKED	38	37	1	4	37	2026-11-26	2	\N
1180	2026-11-25 18:31:00+07	LOCKED	39	37	1	5	37	2026-11-26	2	\N
1181	2026-11-25 18:38:00+07	LOCKED	40	37	1	4	37	2026-11-26	2	\N
1182	2026-11-25 18:45:00+07	LOCKED	41	37	1	4	37	2026-11-26	2	\N
1183	2026-11-25 18:52:00+07	LOCKED	42	37	1	4	37	2026-11-26	2	\N
1184	2026-11-25 19:06:00+07	LOCKED	44	37	1	5	37	2026-11-26	2	\N
1185	2026-11-25 19:13:00+07	LOCKED	45	37	1	4	37	2026-11-26	2	\N
1186	2026-11-25 19:27:00+07	LOCKED	47	37	1	4	37	2026-11-26	2	\N
1187	2026-11-25 19:34:00+07	LOCKED	48	37	1	4	37	2026-11-26	2	\N
1188	2026-11-25 19:48:00+07	LOCKED	50	37	1	4	37	2026-11-26	2	\N
1189	2026-11-25 19:55:00+07	LOCKED	51	37	1	4	37	2026-11-26	2	\N
1190	2026-11-25 20:02:00+07	LOCKED	52	37	1	4	37	2026-11-26	2	\N
1191	2026-11-25 20:09:00+07	LOCKED	53	37	1	4	37	2026-11-26	2	\N
1192	2026-11-25 20:16:00+07	LOCKED	54	37	1	5	37	2026-11-26	2	\N
1193	2026-11-25 20:23:00+07	LOCKED	55	37	1	4	37	2026-11-26	2	\N
1194	2026-11-25 20:30:00+07	LOCKED	56	37	1	4	37	2026-11-26	2	\N
1195	2026-11-25 20:37:00+07	LOCKED	57	37	1	4	37	2026-11-26	2	\N
1196	2026-11-25 20:44:00+07	LOCKED	58	37	1	4	37	2026-11-26	2	\N
1197	2026-11-25 14:54:00+07	LOCKED	8	38	3	4	38	2026-11-26	3	\N
1198	2026-11-25 15:15:00+07	LOCKED	11	38	3	4	38	2026-11-26	3	\N
1199	2026-11-25 15:36:00+07	LOCKED	14	38	3	4	38	2026-11-26	3	\N
1200	2026-11-25 15:57:00+07	LOCKED	17	38	3	5	38	2026-11-26	3	\N
1201	2026-11-25 16:25:00+07	LOCKED	21	38	3	4	38	2026-11-26	3	\N
1202	2026-11-25 16:46:00+07	LOCKED	24	38	3	4	38	2026-11-26	3	\N
1203	2026-11-25 17:07:00+07	LOCKED	27	38	3	5	38	2026-11-26	3	\N
1204	2026-11-25 17:28:00+07	LOCKED	30	38	3	4	38	2026-11-26	3	\N
1205	2026-11-25 18:17:00+07	LOCKED	37	38	3	5	38	2026-11-26	3	\N
1206	2026-11-25 18:38:00+07	LOCKED	40	38	3	4	38	2026-11-26	3	\N
1207	2026-11-25 18:59:00+07	LOCKED	43	38	3	4	38	2026-11-26	3	\N
1208	2026-11-25 19:48:00+07	LOCKED	50	38	3	4	38	2026-11-26	3	\N
1209	2026-11-25 20:09:00+07	LOCKED	53	38	3	4	38	2026-11-26	3	\N
1210	2026-11-25 20:30:00+07	LOCKED	56	38	3	4	38	2026-11-26	3	\N
1211	2026-11-25 20:51:00+07	LOCKED	59	38	3	4	38	2026-11-26	3	\N
1212	2026-11-26 14:12:00+07	LOCKED	2	39	1	4	39	2026-11-27	2	\N
1213	2026-11-26 14:19:00+07	LOCKED	3	39	1	4	39	2026-11-27	2	\N
1214	2026-11-26 14:26:00+07	LOCKED	4	39	2	6	39	2026-11-27	2	\N
1215	2026-11-26 14:33:00+07	LOCKED	5	39	1	4	39	2026-11-27	2	\N
1216	2026-11-26 14:40:00+07	LOCKED	6	39	1	5	39	2026-11-27	2	\N
1217	2026-11-26 14:54:00+07	LOCKED	8	39	1	4	39	2026-11-27	2	\N
1218	2026-11-26 15:01:00+07	LOCKED	9	39	1	4	39	2026-11-27	2	\N
1219	2026-11-26 15:15:00+07	LOCKED	11	39	1	5	39	2026-11-27	2	\N
1220	2026-11-26 15:22:00+07	LOCKED	12	39	1	4	39	2026-11-27	2	\N
1221	2026-11-26 15:29:00+07	LOCKED	13	39	1	4	39	2026-11-27	2	\N
1222	2026-11-26 15:36:00+07	LOCKED	14	39	2	6	39	2026-11-27	2	\N
1223	2026-11-26 15:43:00+07	LOCKED	15	39	1	4	39	2026-11-27	2	\N
1224	2026-11-26 15:50:00+07	LOCKED	16	39	1	5	39	2026-11-27	2	\N
1225	2026-11-26 15:57:00+07	LOCKED	17	39	2	6	39	2026-11-27	2	\N
1226	2026-11-26 16:04:00+07	LOCKED	18	39	1	4	39	2026-11-27	2	\N
1227	2026-11-26 16:11:00+07	LOCKED	19	39	1	4	39	2026-11-27	2	\N
1228	2026-11-26 16:25:00+07	LOCKED	21	39	1	5	39	2026-11-27	2	\N
1229	2026-11-26 16:32:00+07	LOCKED	22	39	1	4	39	2026-11-27	2	\N
1230	2026-11-26 16:46:00+07	LOCKED	24	39	1	4	39	2026-11-27	2	\N
1231	2026-11-26 16:53:00+07	LOCKED	25	39	1	4	39	2026-11-27	2	\N
1232	2026-11-26 17:07:00+07	LOCKED	27	39	2	6	39	2026-11-27	2	\N
1233	2026-11-26 17:14:00+07	LOCKED	28	39	1	4	39	2026-11-27	2	\N
1234	2026-11-26 17:21:00+07	LOCKED	29	39	1	4	39	2026-11-27	2	\N
1235	2026-11-26 17:28:00+07	LOCKED	30	39	2	6	39	2026-11-27	2	\N
1236	2026-11-26 17:35:00+07	LOCKED	31	39	1	5	39	2026-11-27	2	\N
1237	2026-11-26 17:42:00+07	LOCKED	32	39	1	4	39	2026-11-27	2	\N
1238	2026-11-26 17:49:00+07	LOCKED	33	39	2	6	39	2026-11-27	2	\N
1239	2026-11-26 17:56:00+07	LOCKED	34	39	1	4	39	2026-11-27	2	\N
1240	2026-11-26 18:03:00+07	LOCKED	35	39	1	4	39	2026-11-27	2	\N
1241	2026-11-26 18:17:00+07	LOCKED	37	39	1	4	39	2026-11-27	2	\N
1242	2026-11-26 18:24:00+07	LOCKED	38	39	1	4	39	2026-11-27	2	\N
1243	2026-11-26 18:38:00+07	LOCKED	40	39	2	6	39	2026-11-27	2	\N
1244	2026-11-26 18:45:00+07	LOCKED	41	39	1	5	39	2026-11-27	2	\N
1245	2026-11-26 18:52:00+07	LOCKED	42	39	1	4	39	2026-11-27	2	\N
1246	2026-11-26 18:59:00+07	LOCKED	43	39	2	6	39	2026-11-27	2	\N
1247	2026-11-26 19:06:00+07	LOCKED	44	39	1	4	39	2026-11-27	2	\N
1248	2026-11-26 19:13:00+07	LOCKED	45	39	1	4	39	2026-11-27	2	\N
1249	2026-11-26 19:20:00+07	LOCKED	46	39	2	6	39	2026-11-27	2	\N
1250	2026-11-26 19:27:00+07	LOCKED	47	39	1	4	39	2026-11-27	2	\N
1251	2026-11-26 19:34:00+07	LOCKED	48	39	1	4	39	2026-11-27	2	\N
1252	2026-11-26 19:48:00+07	LOCKED	50	39	1	4	39	2026-11-27	2	\N
1253	2026-11-26 19:55:00+07	LOCKED	51	39	1	5	39	2026-11-27	2	\N
1254	2026-11-26 20:09:00+07	LOCKED	53	39	1	4	39	2026-11-27	2	\N
1255	2026-11-26 20:16:00+07	LOCKED	54	39	1	4	39	2026-11-27	2	\N
1256	2026-11-26 20:23:00+07	LOCKED	55	39	1	4	39	2026-11-27	2	\N
1257	2026-11-26 20:30:00+07	LOCKED	56	39	2	6	39	2026-11-27	2	\N
1258	2026-11-26 20:37:00+07	LOCKED	57	39	1	4	39	2026-11-27	2	\N
1259	2026-11-26 20:44:00+07	LOCKED	58	39	1	4	39	2026-11-27	2	\N
1260	2026-11-26 20:51:00+07	LOCKED	59	39	2	6	39	2026-11-27	2	\N
1261	2026-11-26 14:26:00+07	LOCKED	4	40	3	5	40	2026-11-27	3	\N
1262	2026-11-26 14:47:00+07	LOCKED	7	40	3	4	40	2026-11-27	3	\N
1263	2026-11-26 15:36:00+07	LOCKED	14	40	3	5	40	2026-11-27	3	\N
1264	2026-11-26 15:57:00+07	LOCKED	17	40	3	4	40	2026-11-27	3	\N
1265	2026-11-26 16:18:00+07	LOCKED	20	40	3	4	40	2026-11-27	3	\N
1266	2026-11-26 17:07:00+07	LOCKED	27	40	3	4	40	2026-11-27	3	\N
1267	2026-11-26 17:28:00+07	LOCKED	30	40	3	4	40	2026-11-27	3	\N
1268	2026-11-26 17:49:00+07	LOCKED	33	40	3	4	40	2026-11-27	3	\N
1269	2026-11-26 18:10:00+07	LOCKED	36	40	3	4	40	2026-11-27	3	\N
1270	2026-11-26 18:59:00+07	LOCKED	43	40	3	4	40	2026-11-27	3	\N
1271	2026-11-26 19:20:00+07	LOCKED	46	40	3	4	40	2026-11-27	3	\N
1272	2026-11-26 19:41:00+07	LOCKED	49	40	3	5	40	2026-11-27	3	\N
1273	2026-11-26 20:30:00+07	LOCKED	56	40	3	4	40	2026-11-27	3	\N
1274	2026-11-26 20:51:00+07	LOCKED	59	40	3	5	40	2026-11-27	3	\N
\.


--
-- Data for Name: meal_registration_dish; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.meal_registration_dish (meal_registration_id, dish_id) FROM stdin;
1	2
1	19
1	21
1	29
2	1
2	19
2	21
2	29
3	9
3	10
3	19
3	25
3	33
3	41
4	1
4	19
4	21
4	29
5	2
5	19
5	21
5	29
6	2
6	19
6	21
6	29
7	13
7	19
7	26
7	34
8	9
8	10
8	19
8	25
8	33
8	41
9	2
9	19
9	21
9	29
10	1
10	19
10	21
10	29
11	9
11	10
11	19
11	25
11	33
11	41
12	1
12	19
12	21
12	29
13	2
13	19
13	21
13	29
14	9
14	10
14	19
14	25
14	33
14	41
15	2
15	19
15	21
15	29
16	13
16	19
16	26
16	34
17	1
17	19
17	21
17	29
18	2
18	19
18	21
18	29
19	14
19	19
19	26
19	34
20	1
20	19
20	21
20	29
21	2
21	19
21	21
21	29
22	9
22	10
22	19
22	25
22	33
22	41
23	2
23	19
23	21
23	29
24	13
24	19
24	26
24	34
25	9
25	10
25	19
25	25
25	33
25	41
26	1
26	19
26	21
26	29
27	2
27	19
27	21
27	29
28	14
28	19
28	26
28	34
29	1
29	19
29	21
29	29
30	1
30	19
30	21
30	29
31	2
31	19
31	21
31	29
32	9
32	10
32	19
32	25
32	33
32	41
33	1
33	19
33	21
33	29
34	2
34	19
34	21
34	29
35	9
35	10
35	19
35	25
35	33
35	41
36	14
36	19
36	26
36	34
37	1
37	19
37	21
37	29
38	9
38	10
38	19
38	25
38	33
38	41
39	1
39	19
39	21
39	29
40	2
40	19
40	21
40	29
41	2
41	19
41	21
41	29
42	1
42	19
42	21
42	29
43	9
43	10
43	19
43	25
43	33
43	41
44	14
44	19
44	26
44	34
45	1
45	19
45	21
45	29
46	9
46	10
46	19
46	25
46	33
46	41
47	1
47	19
47	21
47	29
48	2
48	19
48	21
48	29
49	9
49	10
49	19
49	25
49	33
49	41
50	8
50	19
50	24
50	32
51	13
51	20
51	26
51	34
52	7
52	19
52	24
52	32
53	8
53	19
53	24
53	32
54	13
54	20
54	26
54	34
55	8
55	19
55	24
55	32
56	13
56	20
56	26
56	34
57	8
57	19
57	24
57	32
58	7
58	19
58	24
58	32
59	8
59	19
59	24
59	32
60	7
60	19
60	24
60	32
61	8
61	19
61	24
61	32
62	7
62	19
62	24
62	32
63	8
63	19
63	24
63	32
64	7
64	19
64	24
64	32
65	4
65	19
65	22
65	30
66	3
66	19
66	22
66	30
67	4
67	19
67	22
67	30
68	3
68	19
68	22
68	30
69	16
69	20
69	27
69	35
70	3
70	19
70	22
70	30
71	4
71	19
71	22
71	30
72	3
72	19
72	22
72	30
73	15
73	20
73	27
73	35
74	4
74	19
74	22
74	30
75	4
75	19
75	22
75	30
76	3
76	19
76	22
76	30
77	3
77	19
77	22
77	30
78	4
78	19
78	22
78	30
79	3
79	19
79	22
79	30
80	4
80	19
80	22
80	30
81	15
81	20
81	27
81	35
82	4
82	19
82	22
82	30
83	3
83	19
83	22
83	30
84	4
84	19
84	22
84	30
85	3
85	19
85	22
85	30
86	3
86	19
86	22
86	30
87	4
87	19
87	22
87	30
88	4
88	19
88	22
88	30
89	15
89	20
89	27
89	35
90	4
90	19
90	22
90	30
91	3
91	19
91	22
91	30
92	4
92	19
92	22
92	30
93	3
93	19
93	22
93	30
94	16
94	20
94	27
94	35
95	3
95	19
95	22
95	30
96	4
96	19
96	22
96	30
97	4
97	19
97	22
97	30
98	15
98	20
98	27
98	35
99	3
99	19
99	22
99	30
100	4
100	19
100	22
100	30
101	3
101	19
101	22
101	30
102	16
102	20
102	27
102	35
103	3
103	19
103	22
103	30
104	4
104	19
104	22
104	30
105	3
105	19
105	22
105	30
106	4
106	19
106	22
106	30
107	15
107	20
107	27
107	35
108	4
108	19
108	22
108	30
109	3
109	19
109	22
109	30
110	4
110	19
110	22
110	30
111	16
111	20
111	27
111	35
112	3
112	19
112	22
112	30
113	3
113	19
113	22
113	30
114	16
114	19
114	27
114	35
115	9
115	19
115	25
115	33
116	10
116	19
116	25
116	33
117	9
117	19
117	25
117	33
118	10
118	19
118	25
118	33
119	9
119	19
119	25
119	33
120	10
120	19
120	25
120	33
121	9
121	19
121	25
121	33
122	10
122	19
122	25
122	33
123	15
123	19
123	27
123	35
124	10
124	19
124	25
124	33
125	15
125	19
125	27
125	35
126	10
126	19
126	25
126	33
127	9
127	19
127	25
127	33
128	6
128	19
128	23
128	31
129	6
129	19
129	23
129	31
130	5
130	19
130	23
130	31
131	1
131	2
131	19
131	22
131	30
131	38
132	18
132	19
132	28
132	36
133	5
133	19
133	23
133	31
134	1
134	2
134	19
134	22
134	30
134	38
135	5
135	19
135	23
135	31
136	6
136	19
136	23
136	31
137	1
137	2
137	19
137	22
137	30
137	38
138	6
138	19
138	23
138	31
139	5
139	19
139	23
139	31
140	5
140	19
140	23
140	31
141	18
141	19
141	28
141	36
142	6
142	19
142	23
142	31
143	5
143	19
143	23
143	31
144	6
144	19
144	23
144	31
145	1
145	2
145	19
145	22
145	30
145	38
146	6
146	19
146	23
146	31
147	5
147	19
147	23
147	31
148	1
148	2
148	19
148	22
148	30
148	38
149	5
149	19
149	23
149	31
150	18
150	19
150	28
150	36
151	1
151	2
151	19
151	22
151	30
151	38
152	6
152	19
152	23
152	31
153	5
153	19
153	23
153	31
154	17
154	19
154	28
154	36
155	6
155	19
155	23
155	31
156	1
156	2
156	19
156	22
156	30
156	38
157	5
157	19
157	23
157	31
158	18
158	19
158	28
158	36
159	1
159	2
159	19
159	22
159	30
159	38
160	6
160	19
160	23
160	31
161	5
161	19
161	23
161	31
162	1
162	2
162	19
162	22
162	30
162	38
163	17
163	19
163	28
163	36
164	6
164	19
164	23
164	31
165	6
165	19
165	23
165	31
166	5
166	19
166	23
166	31
167	5
167	19
167	23
167	31
168	6
168	19
168	23
168	31
169	5
169	19
169	23
169	31
170	1
170	2
170	19
170	22
170	30
170	38
171	17
171	19
171	28
171	36
172	6
172	19
172	23
172	31
173	1
173	2
173	19
173	22
173	30
173	38
174	6
174	19
174	23
174	31
175	5
175	19
175	23
175	31
176	1
176	2
176	19
176	22
176	30
176	38
177	5
177	19
177	23
177	31
178	11
178	19
178	21
178	29
179	12
179	19
179	21
179	29
180	11
180	19
180	21
180	29
181	18
181	20
181	28
181	36
182	11
182	19
182	21
182	29
183	18
183	20
183	28
183	36
184	11
184	19
184	21
184	29
185	12
185	19
185	21
185	29
186	11
186	19
186	21
186	29
187	12
187	19
187	21
187	29
188	11
188	19
188	21
188	29
189	12
189	19
189	21
189	29
190	11
190	19
190	21
190	29
191	12
191	19
191	21
191	29
192	8
192	19
192	24
192	32
193	7
193	19
193	24
193	32
194	8
194	19
194	24
194	32
195	13
195	20
195	26
195	34
196	8
196	19
196	24
196	32
197	7
197	19
197	24
197	32
198	8
198	19
198	24
198	32
199	14
199	20
199	26
199	34
200	7
200	19
200	24
200	32
201	7
201	19
201	24
201	32
202	8
202	19
202	24
202	32
203	13
203	20
203	26
203	34
204	8
204	19
204	24
204	32
205	7
205	19
205	24
205	32
206	8
206	19
206	24
206	32
207	7
207	19
207	24
207	32
208	14
208	20
208	26
208	34
209	7
209	19
209	24
209	32
210	7
210	19
210	24
210	32
211	8
211	19
211	24
211	32
212	8
212	19
212	24
212	32
213	7
213	19
213	24
213	32
214	8
214	19
214	24
214	32
215	7
215	19
215	24
215	32
216	14
216	20
216	26
216	34
217	7
217	19
217	24
217	32
218	8
218	19
218	24
218	32
219	7
219	19
219	24
219	32
220	8
220	19
220	24
220	32
221	13
221	20
221	26
221	34
222	8
222	19
222	24
222	32
223	7
223	19
223	24
223	32
224	7
224	19
224	24
224	32
225	14
225	20
225	26
225	34
226	8
226	19
226	24
226	32
227	7
227	19
227	24
227	32
228	8
228	19
228	24
228	32
229	13
229	20
229	26
229	34
230	8
230	19
230	24
230	32
231	7
231	19
231	24
231	32
232	8
232	19
232	24
232	32
233	7
233	19
233	24
233	32
234	14
234	20
234	26
234	34
235	8
235	19
235	24
235	32
236	7
236	19
236	24
236	32
237	13
237	20
237	26
237	34
238	8
238	19
238	24
238	32
239	7
239	19
239	24
239	32
240	8
240	19
240	24
240	32
241	7
241	19
241	24
241	32
242	13
242	19
242	26
242	34
243	2
243	19
243	22
243	30
244	1
244	19
244	22
244	30
245	2
245	19
245	22
245	30
246	1
246	19
246	22
246	30
247	2
247	19
247	22
247	30
248	1
248	19
248	22
248	30
249	2
249	19
249	22
249	30
250	1
250	19
250	22
250	30
251	14
251	19
251	26
251	34
252	2
252	19
252	22
252	30
253	1
253	19
253	22
253	30
254	14
254	19
254	26
254	34
255	1
255	19
255	22
255	30
256	14
256	19
256	26
256	34
257	9
257	19
257	25
257	33
258	10
258	19
258	25
258	33
259	9
259	19
259	25
259	33
260	5
260	6
260	19
260	24
260	32
260	40
261	15
261	19
261	27
261	35
262	10
262	19
262	25
262	33
263	5
263	6
263	19
263	24
263	32
263	40
264	10
264	19
264	25
264	33
265	9
265	19
265	25
265	33
266	5
266	6
266	19
266	24
266	32
266	40
267	9
267	19
267	25
267	33
268	10
268	19
268	25
268	33
269	10
269	19
269	25
269	33
270	15
270	19
270	27
270	35
271	5
271	6
271	19
271	24
271	32
271	40
272	10
272	19
272	25
272	33
273	9
273	19
273	25
273	33
274	5
274	6
274	19
274	24
274	32
274	40
275	9
275	19
275	25
275	33
276	10
276	19
276	25
276	33
277	5
277	6
277	19
277	24
277	32
277	40
278	10
278	19
278	25
278	33
279	15
279	19
279	27
279	35
280	9
280	19
280	25
280	33
281	10
281	19
281	25
281	33
282	16
282	19
282	27
282	35
283	9
283	19
283	25
283	33
284	10
284	19
284	25
284	33
285	5
285	6
285	19
285	24
285	32
285	40
286	10
286	19
286	25
286	33
287	15
287	19
287	27
287	35
288	5
288	6
288	19
288	24
288	32
288	40
289	9
289	19
289	25
289	33
290	10
290	19
290	25
290	33
291	16
291	19
291	27
291	35
292	9
292	19
292	25
292	33
293	9
293	19
293	25
293	33
294	10
294	19
294	25
294	33
295	5
295	6
295	19
295	24
295	32
295	40
296	9
296	19
296	25
296	33
297	10
297	19
297	25
297	33
298	5
298	6
298	19
298	24
298	32
298	40
299	16
299	19
299	27
299	35
300	9
300	19
300	25
300	33
301	5
301	6
301	19
301	24
301	32
301	40
302	9
302	19
302	25
302	33
303	10
303	19
303	25
303	33
304	10
304	19
304	25
304	33
305	9
305	19
305	25
305	33
306	4
306	19
306	23
306	31
307	3
307	19
307	23
307	31
308	4
308	19
308	23
308	31
309	15
309	20
309	27
309	35
310	3
310	19
310	23
310	31
311	4
311	19
311	23
311	31
312	15
312	20
312	27
312	35
313	4
313	19
313	23
313	31
314	15
314	20
314	27
314	35
315	4
315	19
315	23
315	31
316	3
316	19
316	23
316	31
317	4
317	19
317	23
317	31
318	3
318	19
318	23
318	31
319	4
319	19
319	23
319	31
320	3
320	19
320	23
320	31
321	18
321	20
321	28
321	36
322	7
322	8
322	19
322	25
322	33
322	41
323	11
323	19
323	21
323	29
324	12
324	19
324	21
324	29
325	7
325	8
325	19
325	25
325	33
325	41
326	12
326	19
326	21
326	29
327	11
327	19
327	21
327	29
328	7
328	8
328	19
328	25
328	33
328	41
329	11
329	19
329	21
329	29
330	18
330	20
330	28
330	36
331	12
331	19
331	21
331	29
332	11
332	19
332	21
332	29
333	17
333	20
333	28
333	36
334	12
334	19
334	21
334	29
335	11
335	19
335	21
335	29
336	7
336	8
336	19
336	25
336	33
336	41
337	11
337	19
337	21
337	29
338	18
338	20
338	28
338	36
339	7
339	8
339	19
339	25
339	33
339	41
340	12
340	19
340	21
340	29
341	11
341	19
341	21
341	29
342	17
342	20
342	28
342	36
343	12
343	19
343	21
343	29
344	12
344	19
344	21
344	29
345	11
345	19
345	21
345	29
346	7
346	8
346	19
346	25
346	33
346	41
347	12
347	19
347	21
347	29
348	11
348	19
348	21
348	29
349	7
349	8
349	19
349	25
349	33
349	41
350	17
350	20
350	28
350	36
351	12
351	19
351	21
351	29
352	7
352	8
352	19
352	25
352	33
352	41
353	12
353	19
353	21
353	29
354	11
354	19
354	21
354	29
355	11
355	19
355	21
355	29
356	12
356	19
356	21
356	29
357	7
357	8
357	19
357	25
357	33
357	41
358	17
358	20
358	28
358	36
359	12
359	19
359	21
359	29
360	7
360	8
360	19
360	25
360	33
360	41
361	12
361	19
361	21
361	29
362	11
362	19
362	21
362	29
363	7
363	8
363	19
363	25
363	33
363	41
364	11
364	19
364	21
364	29
365	12
365	19
365	21
365	29
366	12
366	19
366	21
366	29
367	17
367	20
367	28
367	36
368	11
368	19
368	21
368	29
369	6
369	19
369	24
369	32
370	5
370	19
370	24
370	32
371	18
371	19
371	28
371	36
372	5
372	19
372	24
372	32
373	18
373	19
373	28
373	36
374	5
374	19
374	24
374	32
375	6
375	19
375	24
375	32
376	5
376	19
376	24
376	32
377	6
377	19
377	24
377	32
378	5
378	19
378	24
378	32
379	6
379	19
379	24
379	32
380	5
380	19
380	24
380	32
381	6
381	19
381	24
381	32
382	17
382	19
382	28
382	36
383	2
383	19
383	22
383	30
384	14
384	19
384	26
384	34
385	1
385	19
385	22
385	30
386	1
386	19
386	22
386	30
387	2
387	19
387	22
387	30
388	2
388	19
388	22
388	30
389	1
389	19
389	22
389	30
390	2
390	19
390	22
390	30
391	1
391	19
391	22
391	30
392	14
392	19
392	26
392	34
393	1
393	19
393	22
393	30
394	2
394	19
394	22
394	30
395	1
395	19
395	22
395	30
396	2
396	19
396	22
396	30
397	2
397	19
397	22
397	30
398	1
398	19
398	22
398	30
399	1
399	19
399	22
399	30
400	14
400	19
400	26
400	34
401	1
401	19
401	22
401	30
402	2
402	19
402	22
402	30
403	1
403	19
403	22
403	30
404	2
404	19
404	22
404	30
405	13
405	19
405	26
405	34
406	2
406	19
406	22
406	30
407	1
407	19
407	22
407	30
408	1
408	19
408	22
408	30
409	14
409	19
409	26
409	34
410	2
410	19
410	22
410	30
411	1
411	19
411	22
411	30
412	2
412	19
412	22
412	30
413	13
413	19
413	26
413	34
414	2
414	19
414	22
414	30
415	1
415	19
415	22
415	30
416	2
416	19
416	22
416	30
417	1
417	19
417	22
417	30
418	14
418	19
418	26
418	34
419	1
419	19
419	22
419	30
420	2
420	19
420	22
420	30
421	1
421	19
421	22
421	30
422	13
422	19
422	26
422	34
423	2
423	19
423	22
423	30
424	2
424	19
424	22
424	30
425	1
425	19
425	22
425	30
426	14
426	19
426	26
426	34
427	1
427	19
427	22
427	30
428	2
428	19
428	22
428	30
429	1
429	19
429	22
429	30
430	2
430	19
430	22
430	30
431	13
431	19
431	26
431	34
432	7
432	19
432	25
432	33
433	8
433	19
433	25
433	33
434	7
434	19
434	25
434	33
435	8
435	19
435	25
435	33
436	7
436	19
436	25
436	33
437	8
437	19
437	25
437	33
438	7
438	19
438	25
438	33
439	14
439	20
439	26
439	34
440	7
440	19
440	25
440	33
441	14
441	20
441	26
441	34
442	7
442	19
442	25
442	33
443	8
443	19
443	25
443	33
444	7
444	19
444	25
444	33
445	8
445	19
445	25
445	33
446	4
446	19
446	23
446	31
447	11
447	12
447	19
447	22
447	30
447	38
448	4
448	19
448	23
448	31
449	3
449	19
449	23
449	31
450	11
450	12
450	19
450	22
450	30
450	38
451	3
451	19
451	23
451	31
452	4
452	19
452	23
452	31
453	4
453	19
453	23
453	31
454	15
454	20
454	27
454	35
455	3
455	19
455	23
455	31
456	4
456	19
456	23
456	31
457	3
457	19
457	23
457	31
458	11
458	12
458	19
458	22
458	30
458	38
459	3
459	19
459	23
459	31
460	4
460	19
460	23
460	31
461	11
461	12
461	19
461	22
461	30
461	38
462	4
462	19
462	23
462	31
463	15
463	20
463	27
463	35
464	11
464	12
464	19
464	22
464	30
464	38
465	3
465	19
465	23
465	31
466	4
466	19
466	23
466	31
467	16
467	20
467	27
467	35
468	3
468	19
468	23
468	31
469	11
469	12
469	19
469	22
469	30
469	38
470	4
470	19
470	23
470	31
471	15
471	20
471	27
471	35
472	11
472	12
472	19
472	22
472	30
472	38
473	3
473	19
473	23
473	31
474	4
474	19
474	23
474	31
475	11
475	12
475	19
475	22
475	30
475	38
476	16
476	20
476	27
476	35
477	3
477	19
477	23
477	31
478	3
478	19
478	23
478	31
479	4
479	19
479	23
479	31
480	4
480	19
480	23
480	31
481	3
481	19
481	23
481	31
482	4
482	19
482	23
482	31
483	11
483	12
483	19
483	22
483	30
483	38
484	16
484	20
484	27
484	35
485	3
485	19
485	23
485	31
486	11
486	12
486	19
486	22
486	30
486	38
487	3
487	19
487	23
487	31
488	4
488	19
488	23
488	31
489	11
489	12
489	19
489	22
489	30
489	38
490	4
490	19
490	23
490	31
491	3
491	19
491	23
491	31
492	3
492	19
492	23
492	31
493	16
493	20
493	27
493	35
494	11
494	12
494	19
494	22
494	30
494	38
495	3
495	19
495	23
495	31
496	9
496	19
496	21
496	29
497	10
497	19
497	21
497	29
498	15
498	19
498	27
498	35
499	10
499	19
499	21
499	29
500	15
500	19
500	27
500	35
501	10
501	19
501	21
501	29
502	9
502	19
502	21
502	29
503	10
503	19
503	21
503	29
504	9
504	19
504	21
504	29
505	10
505	19
505	21
505	29
506	9
506	19
506	21
506	29
507	10
507	19
507	21
507	29
508	9
508	19
508	21
508	29
509	16
509	19
509	27
509	35
510	10
510	19
510	21
510	29
511	17
511	19
511	28
511	36
512	6
512	19
512	24
512	32
513	6
513	19
513	24
513	32
514	5
514	19
514	24
514	32
515	18
515	19
515	28
515	36
516	5
516	19
516	24
516	32
517	6
517	19
517	24
517	32
518	5
518	19
518	24
518	32
519	6
519	19
519	24
519	32
520	17
520	19
520	28
520	36
521	6
521	19
521	24
521	32
522	6
522	19
522	24
522	32
523	5
523	19
523	24
523	32
524	5
524	19
524	24
524	32
525	6
525	19
525	24
525	32
526	5
526	19
526	24
526	32
527	6
527	19
527	24
527	32
528	17
528	19
528	28
528	36
529	6
529	19
529	24
529	32
530	5
530	19
530	24
530	32
531	6
531	19
531	24
531	32
532	5
532	19
532	24
532	32
533	18
533	19
533	28
533	36
534	5
534	19
534	24
534	32
535	6
535	19
535	24
535	32
536	6
536	19
536	24
536	32
537	17
537	19
537	28
537	36
538	5
538	19
538	24
538	32
539	6
539	19
539	24
539	32
540	5
540	19
540	24
540	32
541	18
541	19
541	28
541	36
542	5
542	19
542	24
542	32
543	6
543	19
543	24
543	32
544	5
544	19
544	24
544	32
545	6
545	19
545	24
545	32
546	17
546	19
546	28
546	36
547	5
547	19
547	24
547	32
548	6
548	19
548	24
548	32
549	18
549	19
549	28
549	36
550	5
550	19
550	24
550	32
551	6
551	19
551	24
551	32
552	5
552	19
552	24
552	32
553	6
553	19
553	24
553	32
554	17
554	19
554	28
554	36
555	6
555	19
555	24
555	32
556	5
556	19
556	24
556	32
557	6
557	19
557	24
557	32
558	18
558	19
558	28
558	36
559	5
559	19
559	24
559	32
560	12
560	19
560	22
560	30
561	11
561	19
561	22
561	30
562	12
562	19
562	22
562	30
563	11
563	19
563	22
563	30
564	12
564	19
564	22
564	30
565	11
565	19
565	22
565	30
566	12
566	19
566	22
566	30
567	17
567	20
567	28
567	36
568	11
568	19
568	22
568	30
569	12
569	19
569	22
569	30
570	17
570	20
570	28
570	36
571	12
571	19
571	22
571	30
572	17
572	20
572	28
572	36
573	12
573	19
573	22
573	30
574	11
574	19
574	22
574	30
575	3
575	4
575	19
575	24
575	32
575	40
576	7
576	19
576	25
576	33
577	8
577	19
577	25
577	33
578	3
578	4
578	19
578	24
578	32
578	40
579	8
579	19
579	25
579	33
580	7
580	19
580	25
580	33
581	7
581	19
581	25
581	33
582	14
582	20
582	26
582	34
583	3
583	4
583	19
583	24
583	32
583	40
584	7
584	19
584	25
584	33
585	8
585	19
585	25
585	33
586	3
586	4
586	19
586	24
586	32
586	40
587	8
587	19
587	25
587	33
588	7
588	19
588	25
588	33
589	3
589	4
589	19
589	24
589	32
589	40
590	7
590	19
590	25
590	33
591	14
591	20
591	26
591	34
592	8
592	19
592	25
592	33
593	7
593	19
593	25
593	33
594	13
594	20
594	26
594	34
595	8
595	19
595	25
595	33
596	7
596	19
596	25
596	33
597	3
597	4
597	19
597	24
597	32
597	40
598	7
598	19
598	25
598	33
599	14
599	20
599	26
599	34
600	3
600	4
600	19
600	24
600	32
600	40
601	8
601	19
601	25
601	33
602	7
602	19
602	25
602	33
603	13
603	20
603	26
603	34
604	8
604	19
604	25
604	33
605	8
605	19
605	25
605	33
606	7
606	19
606	25
606	33
607	3
607	4
607	19
607	24
607	32
607	40
608	8
608	19
608	25
608	33
609	7
609	19
609	25
609	33
610	3
610	4
610	19
610	24
610	32
610	40
611	13
611	20
611	26
611	34
612	8
612	19
612	25
612	33
613	3
613	4
613	19
613	24
613	32
613	40
614	8
614	19
614	25
614	33
615	7
615	19
615	25
615	33
616	7
616	19
616	25
616	33
617	8
617	19
617	25
617	33
618	3
618	4
618	19
618	24
618	32
618	40
619	13
619	20
619	26
619	34
620	8
620	19
620	25
620	33
621	3
621	4
621	19
621	24
621	32
621	40
622	8
622	19
622	25
622	33
623	7
623	19
623	25
623	33
624	2
624	19
624	23
624	31
625	1
625	19
625	23
625	31
626	14
626	19
626	26
626	34
627	2
627	19
627	23
627	31
628	1
628	19
628	23
628	31
629	14
629	19
629	26
629	34
630	1
630	19
630	23
630	31
631	14
631	19
631	26
631	34
632	1
632	19
632	23
632	31
633	2
633	19
633	23
633	31
634	1
634	19
634	23
634	31
635	2
635	19
635	23
635	31
636	1
636	19
636	23
636	31
637	2
637	19
637	23
637	31
638	1
638	19
638	23
638	31
639	10
639	19
639	21
639	29
640	5
640	6
640	19
640	25
640	33
640	41
641	10
641	19
641	21
641	29
642	15
642	19
642	27
642	35
643	9
643	19
643	21
643	29
644	10
644	19
644	21
644	29
645	16
645	19
645	27
645	35
646	9
646	19
646	21
646	29
647	10
647	19
647	21
647	29
648	5
648	6
648	19
648	25
648	33
648	41
649	10
649	19
649	21
649	29
650	15
650	19
650	27
650	35
651	5
651	6
651	19
651	25
651	33
651	41
652	9
652	19
652	21
652	29
653	10
653	19
653	21
653	29
654	16
654	19
654	27
654	35
655	9
655	19
655	21
655	29
656	9
656	19
656	21
656	29
657	10
657	19
657	21
657	29
658	5
658	6
658	19
658	25
658	33
658	41
659	9
659	19
659	21
659	29
660	10
660	19
660	21
660	29
661	5
661	6
661	19
661	25
661	33
661	41
662	16
662	19
662	27
662	35
663	9
663	19
663	21
663	29
664	5
664	6
664	19
664	25
664	33
664	41
665	9
665	19
665	21
665	29
666	10
666	19
666	21
666	29
667	10
667	19
667	21
667	29
668	9
668	19
668	21
668	29
669	5
669	6
669	19
669	25
669	33
669	41
670	16
670	19
670	27
670	35
671	9
671	19
671	21
671	29
672	5
672	6
672	19
672	25
672	33
672	41
673	9
673	19
673	21
673	29
674	10
674	19
674	21
674	29
675	5
675	6
675	19
675	25
675	33
675	41
676	10
676	19
676	21
676	29
677	9
677	19
677	21
677	29
678	9
678	19
678	21
678	29
679	16
679	19
679	27
679	35
680	10
680	19
680	21
680	29
681	9
681	19
681	21
681	29
682	10
682	19
682	21
682	29
683	5
683	6
683	19
683	25
683	33
683	41
684	10
684	19
684	21
684	29
685	9
685	19
685	21
685	29
686	5
686	6
686	19
686	25
686	33
686	41
687	9
687	19
687	21
687	29
688	15
688	20
688	27
688	35
689	4
689	19
689	24
689	32
690	15
690	20
690	27
690	35
691	4
691	19
691	24
691	32
692	3
692	19
692	24
692	32
693	4
693	19
693	24
693	32
694	3
694	19
694	24
694	32
695	4
695	19
695	24
695	32
696	3
696	19
696	24
696	32
697	4
697	19
697	24
697	32
698	3
698	19
698	24
698	32
699	16
699	20
699	27
699	35
700	3
700	19
700	24
700	32
701	16
701	20
701	27
701	35
702	11
702	19
702	22
702	30
703	12
703	19
703	22
703	30
704	11
704	19
704	22
704	30
705	12
705	19
705	22
705	30
706	17
706	20
706	28
706	36
707	12
707	19
707	22
707	30
708	11
708	19
708	22
708	30
709	12
709	19
709	22
709	30
710	11
710	19
710	22
710	30
711	11
711	19
711	22
711	30
712	12
712	19
712	22
712	30
713	12
713	19
713	22
713	30
714	17
714	20
714	28
714	36
715	12
715	19
715	22
715	30
716	11
716	19
716	22
716	30
717	12
717	19
717	22
717	30
718	11
718	19
718	22
718	30
719	18
719	20
719	28
719	36
720	11
720	19
720	22
720	30
721	12
721	19
721	22
721	30
722	12
722	19
722	22
722	30
723	17
723	20
723	28
723	36
724	11
724	19
724	22
724	30
725	12
725	19
725	22
725	30
726	11
726	19
726	22
726	30
727	18
727	20
727	28
727	36
728	11
728	19
728	22
728	30
729	12
729	19
729	22
729	30
730	11
730	19
730	22
730	30
731	12
731	19
731	22
731	30
732	17
732	20
732	28
732	36
733	12
733	19
733	22
733	30
734	11
734	19
734	22
734	30
735	12
735	19
735	22
735	30
736	18
736	20
736	28
736	36
737	11
737	19
737	22
737	30
738	11
738	19
738	22
738	30
739	12
739	19
739	22
739	30
740	17
740	20
740	28
740	36
741	12
741	19
741	22
741	30
742	11
742	19
742	22
742	30
743	12
743	19
743	22
743	30
744	11
744	19
744	22
744	30
745	18
745	20
745	28
745	36
746	11
746	19
746	22
746	30
747	11
747	19
747	22
747	30
748	12
748	19
748	22
748	30
749	12
749	19
749	22
749	30
750	11
750	19
750	22
750	30
751	5
751	19
751	25
751	33
752	6
752	19
752	25
752	33
753	5
753	19
753	25
753	33
754	6
754	19
754	25
754	33
755	5
755	19
755	25
755	33
756	6
756	19
756	25
756	33
757	17
757	19
757	28
757	36
758	6
758	19
758	25
758	33
759	17
759	19
759	28
759	36
760	6
760	19
760	25
760	33
761	5
761	19
761	25
761	33
762	6
762	19
762	25
762	33
763	5
763	19
763	25
763	33
764	6
764	19
764	25
764	33
765	1
765	19
765	23
765	31
766	14
766	19
766	26
766	34
767	2
767	19
767	23
767	31
768	1
768	19
768	23
768	31
769	2
769	19
769	23
769	31
770	9
770	10
770	19
770	22
770	30
770	38
771	2
771	19
771	23
771	31
772	1
772	19
772	23
772	31
773	9
773	10
773	19
773	22
773	30
773	38
774	1
774	19
774	23
774	31
775	14
775	19
775	26
775	34
776	9
776	10
776	19
776	22
776	30
776	38
777	2
777	19
777	23
777	31
778	1
778	19
778	23
778	31
779	13
779	19
779	26
779	34
780	2
780	19
780	23
780	31
781	9
781	10
781	19
781	22
781	30
781	38
782	1
782	19
782	23
782	31
783	14
783	19
783	26
783	34
784	9
784	10
784	19
784	22
784	30
784	38
785	2
785	19
785	23
785	31
786	1
786	19
786	23
786	31
787	9
787	10
787	19
787	22
787	30
787	38
788	13
788	19
788	26
788	34
789	2
789	19
789	23
789	31
790	2
790	19
790	23
790	31
791	1
791	19
791	23
791	31
792	1
792	19
792	23
792	31
793	2
793	19
793	23
793	31
794	1
794	19
794	23
794	31
795	9
795	10
795	19
795	22
795	30
795	38
796	13
796	19
796	26
796	34
797	2
797	19
797	23
797	31
798	9
798	10
798	19
798	22
798	30
798	38
799	2
799	19
799	23
799	31
800	1
800	19
800	23
800	31
801	9
801	10
801	19
801	22
801	30
801	38
802	1
802	19
802	23
802	31
803	2
803	19
803	23
803	31
804	2
804	19
804	23
804	31
805	13
805	19
805	26
805	34
806	9
806	10
806	19
806	22
806	30
806	38
807	2
807	19
807	23
807	31
808	1
808	19
808	23
808	31
809	9
809	10
809	19
809	22
809	30
809	38
810	1
810	19
810	23
810	31
811	2
811	19
811	23
811	31
812	9
812	10
812	19
812	22
812	30
812	38
813	2
813	19
813	23
813	31
814	13
814	19
814	26
814	34
815	14
815	20
815	26
815	34
816	7
816	19
816	21
816	29
817	14
817	20
817	26
817	34
818	7
818	19
818	21
818	29
819	8
819	19
819	21
819	29
820	7
820	19
820	21
820	29
821	8
821	19
821	21
821	29
822	7
822	19
822	21
822	29
823	8
823	19
823	21
823	29
824	7
824	19
824	21
824	29
825	8
825	19
825	21
825	29
826	13
826	20
826	26
826	34
827	7
827	19
827	21
827	29
828	8
828	19
828	21
828	29
829	13
829	20
829	26
829	34
830	4
830	19
830	24
830	32
831	3
831	19
831	24
831	32
832	4
832	19
832	24
832	32
833	3
833	19
833	24
833	32
834	16
834	20
834	27
834	35
835	3
835	19
835	24
835	32
836	3
836	19
836	24
836	32
837	4
837	19
837	24
837	32
838	4
838	19
838	24
838	32
839	3
839	19
839	24
839	32
840	4
840	19
840	24
840	32
841	3
841	19
841	24
841	32
842	16
842	20
842	27
842	35
843	3
843	19
843	24
843	32
844	4
844	19
844	24
844	32
845	3
845	19
845	24
845	32
846	4
846	19
846	24
846	32
847	15
847	20
847	27
847	35
848	4
848	19
848	24
848	32
849	3
849	19
849	24
849	32
850	3
850	19
850	24
850	32
851	16
851	20
851	27
851	35
852	4
852	19
852	24
852	32
853	3
853	19
853	24
853	32
854	4
854	19
854	24
854	32
855	15
855	20
855	27
855	35
856	4
856	19
856	24
856	32
857	3
857	19
857	24
857	32
858	4
858	19
858	24
858	32
859	3
859	19
859	24
859	32
860	16
860	20
860	27
860	35
861	4
861	19
861	24
861	32
862	3
862	19
862	24
862	32
863	15
863	20
863	27
863	35
864	4
864	19
864	24
864	32
865	3
865	19
865	24
865	32
866	4
866	19
866	24
866	32
867	3
867	19
867	24
867	32
868	16
868	20
868	27
868	35
869	3
869	19
869	24
869	32
870	4
870	19
870	24
870	32
871	3
871	19
871	24
871	32
872	15
872	20
872	27
872	35
873	4
873	19
873	24
873	32
874	4
874	19
874	24
874	32
875	3
875	19
875	24
875	32
876	3
876	19
876	24
876	32
877	4
877	19
877	24
877	32
878	3
878	19
878	24
878	32
879	10
879	19
879	22
879	30
880	9
880	19
880	22
880	30
881	10
881	19
881	22
881	30
882	9
882	19
882	22
882	30
883	10
883	19
883	22
883	30
884	9
884	19
884	22
884	30
885	16
885	19
885	27
885	35
886	10
886	19
886	22
886	30
887	9
887	19
887	22
887	30
888	16
888	19
888	27
888	35
889	9
889	19
889	22
889	30
890	16
890	19
890	27
890	35
891	9
891	19
891	22
891	30
892	10
892	19
892	22
892	30
893	9
893	19
893	22
893	30
894	6
894	19
894	25
894	33
895	17
895	19
895	28
895	36
896	1
896	2
896	19
896	24
896	32
896	40
897	6
897	19
897	25
897	33
898	5
898	19
898	25
898	33
899	1
899	2
899	19
899	24
899	32
899	40
900	5
900	19
900	25
900	33
901	6
901	19
901	25
901	33
902	1
902	2
902	19
902	24
902	32
902	40
903	6
903	19
903	25
903	33
904	17
904	19
904	28
904	36
905	5
905	19
905	25
905	33
906	6
906	19
906	25
906	33
907	18
907	19
907	28
907	36
908	5
908	19
908	25
908	33
909	6
909	19
909	25
909	33
910	1
910	2
910	19
910	24
910	32
910	40
911	6
911	19
911	25
911	33
912	17
912	19
912	28
912	36
913	1
913	2
913	19
913	24
913	32
913	40
914	5
914	19
914	25
914	33
915	6
915	19
915	25
915	33
916	18
916	19
916	28
916	36
917	5
917	19
917	25
917	33
918	5
918	19
918	25
918	33
919	6
919	19
919	25
919	33
920	1
920	2
920	19
920	24
920	32
920	40
921	5
921	19
921	25
921	33
922	6
922	19
922	25
922	33
923	1
923	2
923	19
923	24
923	32
923	40
924	18
924	19
924	28
924	36
925	5
925	19
925	25
925	33
926	1
926	2
926	19
926	24
926	32
926	40
927	5
927	19
927	25
927	33
928	6
928	19
928	25
928	33
929	6
929	19
929	25
929	33
930	5
930	19
930	25
930	33
931	1
931	2
931	19
931	24
931	32
931	40
932	18
932	19
932	28
932	36
933	5
933	19
933	25
933	33
934	1
934	2
934	19
934	24
934	32
934	40
935	5
935	19
935	25
935	33
936	6
936	19
936	25
936	33
937	1
937	2
937	19
937	24
937	32
937	40
938	6
938	19
938	25
938	33
939	5
939	19
939	25
939	33
940	5
940	19
940	25
940	33
941	18
941	19
941	28
941	36
942	11
942	19
942	23
942	31
943	12
943	19
943	23
943	31
944	17
944	20
944	28
944	36
945	12
945	19
945	23
945	31
946	17
946	20
946	28
946	36
947	12
947	19
947	23
947	31
948	11
948	19
948	23
948	31
949	12
949	19
949	23
949	31
950	11
950	19
950	23
950	31
951	12
951	19
951	23
951	31
952	11
952	19
952	23
952	31
953	12
953	19
953	23
953	31
954	11
954	19
954	23
954	31
955	18
955	20
955	28
955	36
956	13
956	20
956	26
956	34
957	8
957	19
957	21
957	29
958	7
958	19
958	21
958	29
959	3
959	4
959	19
959	25
959	33
959	41
960	7
960	19
960	21
960	29
961	14
961	20
961	26
961	34
962	3
962	4
962	19
962	25
962	33
962	41
963	8
963	19
963	21
963	29
964	7
964	19
964	21
964	29
965	13
965	20
965	26
965	34
966	8
966	19
966	21
966	29
967	8
967	19
967	21
967	29
968	7
968	19
968	21
968	29
969	3
969	4
969	19
969	25
969	33
969	41
970	8
970	19
970	21
970	29
971	7
971	19
971	21
971	29
972	3
972	4
972	19
972	25
972	33
972	41
973	13
973	20
973	26
973	34
974	8
974	19
974	21
974	29
975	3
975	4
975	19
975	25
975	33
975	41
976	8
976	19
976	21
976	29
977	7
977	19
977	21
977	29
978	7
978	19
978	21
978	29
979	8
979	19
979	21
979	29
980	3
980	4
980	19
980	25
980	33
980	41
981	13
981	20
981	26
981	34
982	8
982	19
982	21
982	29
983	3
983	4
983	19
983	25
983	33
983	41
984	8
984	19
984	21
984	29
985	7
985	19
985	21
985	29
986	3
986	4
986	19
986	25
986	33
986	41
987	7
987	19
987	21
987	29
988	8
988	19
988	21
988	29
989	8
989	19
989	21
989	29
990	13
990	20
990	26
990	34
991	7
991	19
991	21
991	29
992	8
992	19
992	21
992	29
993	7
993	19
993	21
993	29
994	3
994	4
994	19
994	25
994	33
994	41
995	7
995	19
995	21
995	29
996	8
996	19
996	21
996	29
997	3
997	4
997	19
997	25
997	33
997	41
998	8
998	19
998	21
998	29
999	13
999	20
999	26
999	34
1000	3
1000	4
1000	19
1000	25
1000	33
1000	41
1001	7
1001	19
1001	21
1001	29
1002	8
1002	19
1002	21
1002	29
1003	14
1003	20
1003	26
1003	34
1004	7
1004	19
1004	21
1004	29
1005	14
1005	19
1005	26
1005	34
1006	1
1006	19
1006	24
1006	32
1007	2
1007	19
1007	24
1007	32
1008	1
1008	19
1008	24
1008	32
1009	2
1009	19
1009	24
1009	32
1010	1
1010	19
1010	24
1010	32
1011	2
1011	19
1011	24
1011	32
1012	1
1012	19
1012	24
1012	32
1013	2
1013	19
1013	24
1013	32
1014	13
1014	19
1014	26
1014	34
1015	2
1015	19
1015	24
1015	32
1016	13
1016	19
1016	26
1016	34
1017	2
1017	19
1017	24
1017	32
1018	1
1018	19
1018	24
1018	32
1019	10
1019	19
1019	22
1019	30
1020	9
1020	19
1020	22
1020	30
1021	10
1021	19
1021	22
1021	30
1022	10
1022	19
1022	22
1022	30
1023	9
1023	19
1023	22
1023	30
1024	9
1024	19
1024	22
1024	30
1025	16
1025	19
1025	27
1025	35
1026	9
1026	19
1026	22
1026	30
1027	10
1027	19
1027	22
1027	30
1028	9
1028	19
1028	22
1028	30
1029	10
1029	19
1029	22
1029	30
1030	15
1030	19
1030	27
1030	35
1031	10
1031	19
1031	22
1031	30
1032	9
1032	19
1032	22
1032	30
1033	9
1033	19
1033	22
1033	30
1034	16
1034	19
1034	27
1034	35
1035	10
1035	19
1035	22
1035	30
1036	9
1036	19
1036	22
1036	30
1037	10
1037	19
1037	22
1037	30
1038	15
1038	19
1038	27
1038	35
1039	10
1039	19
1039	22
1039	30
1040	9
1040	19
1040	22
1040	30
1041	10
1041	19
1041	22
1041	30
1042	9
1042	19
1042	22
1042	30
1043	16
1043	19
1043	27
1043	35
1044	9
1044	19
1044	22
1044	30
1045	10
1045	19
1045	22
1045	30
1046	9
1046	19
1046	22
1046	30
1047	15
1047	19
1047	27
1047	35
1048	10
1048	19
1048	22
1048	30
1049	10
1049	19
1049	22
1049	30
1050	9
1050	19
1050	22
1050	30
1051	16
1051	19
1051	27
1051	35
1052	9
1052	19
1052	22
1052	30
1053	10
1053	19
1053	22
1053	30
1054	9
1054	19
1054	22
1054	30
1055	10
1055	19
1055	22
1055	30
1056	15
1056	19
1056	27
1056	35
1057	10
1057	19
1057	22
1057	30
1058	10
1058	19
1058	22
1058	30
1059	9
1059	19
1059	22
1059	30
1060	9
1060	19
1060	22
1060	30
1061	10
1061	19
1061	22
1061	30
1062	9
1062	19
1062	22
1062	30
1063	10
1063	19
1063	22
1063	30
1064	15
1064	19
1064	27
1064	35
1065	10
1065	19
1065	22
1065	30
1066	9
1066	19
1066	22
1066	30
1067	10
1067	19
1067	22
1067	30
1068	9
1068	19
1068	22
1068	30
1069	4
1069	19
1069	25
1069	33
1070	3
1070	19
1070	25
1070	33
1071	4
1071	19
1071	25
1071	33
1072	3
1072	19
1072	25
1072	33
1073	16
1073	20
1073	27
1073	35
1074	3
1074	19
1074	25
1074	33
1075	16
1075	20
1075	27
1075	35
1076	3
1076	19
1076	25
1076	33
1077	4
1077	19
1077	25
1077	33
1078	3
1078	19
1078	25
1078	33
1079	4
1079	19
1079	25
1079	33
1080	3
1080	19
1080	25
1080	33
1081	4
1081	19
1081	25
1081	33
1082	3
1082	19
1082	25
1082	33
1083	7
1083	8
1083	19
1083	22
1083	30
1083	38
1084	11
1084	19
1084	23
1084	31
1085	12
1085	19
1085	23
1085	31
1086	7
1086	8
1086	19
1086	22
1086	30
1086	38
1087	12
1087	19
1087	23
1087	31
1088	17
1088	20
1088	28
1088	36
1089	7
1089	8
1089	19
1089	22
1089	30
1089	38
1090	11
1090	19
1090	23
1090	31
1091	12
1091	19
1091	23
1091	31
1092	18
1092	20
1092	28
1092	36
1093	11
1093	19
1093	23
1093	31
1094	7
1094	8
1094	19
1094	22
1094	30
1094	38
1095	12
1095	19
1095	23
1095	31
1096	17
1096	20
1096	28
1096	36
1097	7
1097	8
1097	19
1097	22
1097	30
1097	38
1098	11
1098	19
1098	23
1098	31
1099	12
1099	19
1099	23
1099	31
1100	7
1100	8
1100	19
1100	22
1100	30
1100	38
1101	18
1101	20
1101	28
1101	36
1102	11
1102	19
1102	23
1102	31
1103	11
1103	19
1103	23
1103	31
1104	12
1104	19
1104	23
1104	31
1105	12
1105	19
1105	23
1105	31
1106	11
1106	19
1106	23
1106	31
1107	12
1107	19
1107	23
1107	31
1108	7
1108	8
1108	19
1108	22
1108	30
1108	38
1109	18
1109	20
1109	28
1109	36
1110	11
1110	19
1110	23
1110	31
1111	7
1111	8
1111	19
1111	22
1111	30
1111	38
1112	11
1112	19
1112	23
1112	31
1113	12
1113	19
1113	23
1113	31
1114	7
1114	8
1114	19
1114	22
1114	30
1114	38
1115	12
1115	19
1115	23
1115	31
1116	11
1116	19
1116	23
1116	31
1117	11
1117	19
1117	23
1117	31
1118	18
1118	20
1118	28
1118	36
1119	7
1119	8
1119	19
1119	22
1119	30
1119	38
1120	11
1120	19
1120	23
1120	31
1121	12
1121	19
1121	23
1121	31
1122	7
1122	8
1122	19
1122	22
1122	30
1122	38
1123	12
1123	19
1123	23
1123	31
1124	11
1124	19
1124	23
1124	31
1125	7
1125	8
1125	19
1125	22
1125	30
1125	38
1126	11
1126	19
1126	23
1126	31
1127	18
1127	20
1127	28
1127	36
1128	12
1128	19
1128	23
1128	31
1129	11
1129	19
1129	23
1129	31
1130	17
1130	20
1130	28
1130	36
1131	12
1131	19
1131	23
1131	31
1132	11
1132	19
1132	23
1132	31
1133	6
1133	19
1133	21
1133	29
1134	17
1134	19
1134	28
1134	36
1135	6
1135	19
1135	21
1135	29
1136	5
1136	19
1136	21
1136	29
1137	6
1137	19
1137	21
1137	29
1138	5
1138	19
1138	21
1138	29
1139	6
1139	19
1139	21
1139	29
1140	5
1140	19
1140	21
1140	29
1141	6
1141	19
1141	21
1141	29
1142	5
1142	19
1142	21
1142	29
1143	18
1143	19
1143	28
1143	36
1144	6
1144	19
1144	21
1144	29
1145	5
1145	19
1145	21
1145	29
1146	18
1146	19
1146	28
1146	36
1147	5
1147	19
1147	21
1147	29
1148	2
1148	19
1148	24
1148	32
1149	1
1149	19
1149	24
1149	32
1150	1
1150	19
1150	24
1150	32
1151	2
1151	19
1151	24
1151	32
1152	1
1152	19
1152	24
1152	32
1153	2
1153	19
1153	24
1153	32
1154	13
1154	19
1154	26
1154	34
1155	2
1155	19
1155	24
1155	32
1156	1
1156	19
1156	24
1156	32
1157	2
1157	19
1157	24
1157	32
1158	1
1158	19
1158	24
1158	32
1159	14
1159	19
1159	26
1159	34
1160	1
1160	19
1160	24
1160	32
1161	2
1161	19
1161	24
1161	32
1162	2
1162	19
1162	24
1162	32
1163	13
1163	19
1163	26
1163	34
1164	1
1164	19
1164	24
1164	32
1165	2
1165	19
1165	24
1165	32
1166	1
1166	19
1166	24
1166	32
1167	14
1167	19
1167	26
1167	34
1168	1
1168	19
1168	24
1168	32
1169	2
1169	19
1169	24
1169	32
1170	1
1170	19
1170	24
1170	32
1171	2
1171	19
1171	24
1171	32
1172	13
1172	19
1172	26
1172	34
1173	1
1173	19
1173	24
1173	32
1174	2
1174	19
1174	24
1174	32
1175	14
1175	19
1175	26
1175	34
1176	1
1176	19
1176	24
1176	32
1177	2
1177	19
1177	24
1177	32
1178	1
1178	19
1178	24
1178	32
1179	2
1179	19
1179	24
1179	32
1180	13
1180	19
1180	26
1180	34
1181	2
1181	19
1181	24
1181	32
1182	1
1182	19
1182	24
1182	32
1183	2
1183	19
1183	24
1183	32
1184	14
1184	19
1184	26
1184	34
1185	1
1185	19
1185	24
1185	32
1186	1
1186	19
1186	24
1186	32
1187	2
1187	19
1187	24
1187	32
1188	2
1188	19
1188	24
1188	32
1189	1
1189	19
1189	24
1189	32
1190	2
1190	19
1190	24
1190	32
1191	1
1191	19
1191	24
1191	32
1192	14
1192	19
1192	26
1192	34
1193	1
1193	19
1193	24
1193	32
1194	2
1194	19
1194	24
1194	32
1195	1
1195	19
1195	24
1195	32
1196	2
1196	19
1196	24
1196	32
1197	8
1197	19
1197	22
1197	30
1198	7
1198	19
1198	22
1198	30
1199	8
1199	19
1199	22
1199	30
1200	13
1200	20
1200	26
1200	34
1201	7
1201	19
1201	22
1201	30
1202	8
1202	19
1202	22
1202	30
1203	13
1203	20
1203	26
1203	34
1204	8
1204	19
1204	22
1204	30
1205	13
1205	20
1205	26
1205	34
1206	8
1206	19
1206	22
1206	30
1207	7
1207	19
1207	22
1207	30
1208	8
1208	19
1208	22
1208	30
1209	7
1209	19
1209	22
1209	30
1210	8
1210	19
1210	22
1210	30
1211	7
1211	19
1211	22
1211	30
1212	4
1212	19
1212	25
1212	33
1213	3
1213	19
1213	25
1213	33
1214	11
1214	12
1214	19
1214	24
1214	32
1214	40
1215	3
1215	19
1215	25
1215	33
1216	16
1216	20
1216	27
1216	35
1217	4
1217	19
1217	25
1217	33
1218	3
1218	19
1218	25
1218	33
1219	15
1219	20
1219	27
1219	35
1220	4
1220	19
1220	25
1220	33
1221	3
1221	19
1221	25
1221	33
1222	11
1222	12
1222	19
1222	24
1222	32
1222	40
1223	3
1223	19
1223	25
1223	33
1224	16
1224	20
1224	27
1224	35
1225	11
1225	12
1225	19
1225	24
1225	32
1225	40
1226	4
1226	19
1226	25
1226	33
1227	3
1227	19
1227	25
1227	33
1228	15
1228	20
1228	27
1228	35
1229	4
1229	19
1229	25
1229	33
1230	4
1230	19
1230	25
1230	33
1231	3
1231	19
1231	25
1231	33
1232	11
1232	12
1232	19
1232	24
1232	32
1232	40
1233	4
1233	19
1233	25
1233	33
1234	3
1234	19
1234	25
1234	33
1235	11
1235	12
1235	19
1235	24
1235	32
1235	40
1236	15
1236	20
1236	27
1236	35
1237	4
1237	19
1237	25
1237	33
1238	11
1238	12
1238	19
1238	24
1238	32
1238	40
1239	4
1239	19
1239	25
1239	33
1240	3
1240	19
1240	25
1240	33
1241	3
1241	19
1241	25
1241	33
1242	4
1242	19
1242	25
1242	33
1243	11
1243	12
1243	19
1243	24
1243	32
1243	40
1244	15
1244	20
1244	27
1244	35
1245	4
1245	19
1245	25
1245	33
1246	11
1246	12
1246	19
1246	24
1246	32
1246	40
1247	4
1247	19
1247	25
1247	33
1248	3
1248	19
1248	25
1248	33
1249	11
1249	12
1249	19
1249	24
1249	32
1249	40
1250	3
1250	19
1250	25
1250	33
1251	4
1251	19
1251	25
1251	33
1252	4
1252	19
1252	25
1252	33
1253	15
1253	20
1253	27
1253	35
1254	3
1254	19
1254	25
1254	33
1255	4
1255	19
1255	25
1255	33
1256	3
1256	19
1256	25
1256	33
1257	11
1257	12
1257	19
1257	24
1257	32
1257	40
1258	3
1258	19
1258	25
1258	33
1259	4
1259	19
1259	25
1259	33
1260	11
1260	12
1260	19
1260	24
1260	32
1260	40
1261	16
1261	19
1261	27
1261	35
1262	9
1262	19
1262	23
1262	31
1263	16
1263	19
1263	27
1263	35
1264	9
1264	19
1264	23
1264	31
1265	10
1265	19
1265	23
1265	31
1266	9
1266	19
1266	23
1266	31
1267	10
1267	19
1267	23
1267	31
1268	9
1268	19
1268	23
1268	31
1269	10
1269	19
1269	23
1269	31
1270	9
1270	19
1270	23
1270	31
1271	10
1271	19
1271	23
1271	31
1272	15
1272	19
1272	27
1272	35
1273	10
1273	19
1273	23
1273	31
1274	15
1274	19
1274	27
1274	35
\.


--
-- Data for Name: menu_cell; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.menu_cell (id, package_code, hidden, shift_day_id, dish_structure_item_id, dish_id, serving_menu_id) FROM stdin;
1	G00001	f	1	1	1	1
2	G00001	f	1	2	2	1
3	G00001	f	1	3	13	1
4	G00001	f	1	4	14	1
5	G00001	f	1	5	19	1
6	G00001	f	1	6	19	1
7	G00001	f	1	7	21	1
8	G00001	f	1	8	26	1
9	G00001	f	1	9	29	1
10	G00001	f	1	10	34	1
11	G00002	f	1	1	9	2
12	G00002	f	1	2	10	2
13	G00002	f	1	5	19	2
14	G00002	f	1	7	25	2
15	G00002	f	1	9	33	2
16	G00002	f	1	11	41	2
17	G00001	f	2	1	7	3
18	G00001	f	2	2	8	3
19	G00001	f	2	3	13	3
20	G00001	f	2	4	14	3
21	G00001	f	2	5	19	3
22	G00001	f	2	6	20	3
23	G00001	f	2	7	24	3
24	G00001	f	2	8	26	3
25	G00001	f	2	9	32	3
26	G00001	f	2	10	34	3
27	G00001	f	3	1	3	1
28	G00001	f	3	2	4	1
29	G00001	f	3	3	15	1
30	G00001	f	3	4	16	1
31	G00001	f	3	5	19	1
32	G00001	f	3	6	20	1
33	G00001	f	3	7	22	1
34	G00001	f	3	8	27	1
35	G00001	f	3	9	30	1
36	G00001	f	3	10	35	1
37	G00001	f	4	1	9	3
38	G00001	f	4	2	10	3
39	G00001	f	4	3	15	3
40	G00001	f	4	4	16	3
41	G00001	f	4	5	19	3
42	G00001	f	4	6	19	3
43	G00001	f	4	7	25	3
44	G00001	f	4	8	27	3
45	G00001	f	4	9	33	3
46	G00001	f	4	10	35	3
47	G00001	f	5	1	5	1
48	G00001	f	5	2	6	1
49	G00001	f	5	3	17	1
50	G00001	f	5	4	18	1
51	G00001	f	5	5	19	1
52	G00001	f	5	6	19	1
53	G00001	f	5	7	23	1
54	G00001	f	5	8	28	1
55	G00001	f	5	9	31	1
56	G00001	f	5	10	36	1
57	G00002	f	5	1	1	2
58	G00002	f	5	2	2	2
59	G00002	f	5	5	19	2
60	G00002	f	5	7	22	2
61	G00002	f	5	9	30	2
62	G00002	f	5	11	38	2
63	G00001	f	6	1	11	3
64	G00001	f	6	2	12	3
65	G00001	f	6	3	17	3
66	G00001	f	6	4	18	3
67	G00001	f	6	5	19	3
68	G00001	f	6	6	20	3
69	G00001	f	6	7	21	3
70	G00001	f	6	8	28	3
71	G00001	f	6	9	29	3
72	G00001	f	6	10	36	3
73	G00001	f	7	1	7	1
74	G00001	f	7	2	8	1
75	G00001	f	7	3	13	1
76	G00001	f	7	4	14	1
77	G00001	f	7	5	19	1
78	G00001	f	7	6	20	1
79	G00001	f	7	7	24	1
80	G00001	f	7	8	26	1
81	G00001	f	7	9	32	1
82	G00001	f	7	10	34	1
83	G00001	f	8	1	1	3
84	G00001	f	8	2	2	3
85	G00001	f	8	3	13	3
86	G00001	f	8	4	14	3
87	G00001	f	8	5	19	3
88	G00001	f	8	6	19	3
89	G00001	f	8	7	22	3
90	G00001	f	8	8	26	3
91	G00001	f	8	9	30	3
92	G00001	f	8	10	34	3
93	G00001	f	9	1	9	1
94	G00001	f	9	2	10	1
95	G00001	f	9	3	15	1
96	G00001	f	9	4	16	1
97	G00001	f	9	5	19	1
98	G00001	f	9	6	19	1
99	G00001	f	9	7	25	1
100	G00001	f	9	8	27	1
101	G00001	f	9	9	33	1
102	G00001	f	9	10	35	1
103	G00002	f	9	1	5	2
104	G00002	f	9	2	6	2
105	G00002	f	9	5	19	2
106	G00002	f	9	7	24	2
107	G00002	f	9	9	32	2
108	G00002	f	9	11	40	2
109	G00001	f	10	1	3	3
110	G00001	f	10	2	4	3
111	G00001	f	10	3	15	3
112	G00001	f	10	4	16	3
113	G00001	f	10	5	19	3
114	G00001	f	10	6	20	3
115	G00001	f	10	7	23	3
116	G00001	f	10	8	27	3
117	G00001	f	10	9	31	3
118	G00001	f	10	10	35	3
119	G00001	f	11	1	11	1
120	G00001	f	11	2	12	1
121	G00001	f	11	3	17	1
122	G00001	f	11	4	18	1
123	G00001	f	11	5	19	1
124	G00001	f	11	6	20	1
125	G00001	f	11	7	21	1
126	G00001	f	11	8	28	1
127	G00001	f	11	9	29	1
128	G00001	f	11	10	36	1
129	G00002	f	11	1	7	2
130	G00002	f	11	2	8	2
131	G00002	f	11	5	19	2
132	G00002	f	11	7	25	2
133	G00002	f	11	9	33	2
134	G00002	f	11	11	41	2
135	G00001	f	12	1	5	3
136	G00001	f	12	2	6	3
137	G00001	f	12	3	17	3
138	G00001	f	12	4	18	3
139	G00001	f	12	5	19	3
140	G00001	f	12	6	19	3
141	G00001	f	12	7	24	3
142	G00001	f	12	8	28	3
143	G00001	f	12	9	32	3
144	G00001	f	12	10	36	3
145	G00001	f	13	1	1	1
146	G00001	f	13	2	2	1
147	G00001	f	13	3	13	1
148	G00001	f	13	4	14	1
149	G00001	f	13	5	19	1
150	G00001	f	13	6	19	1
151	G00001	f	13	7	22	1
152	G00001	f	13	8	26	1
153	G00001	f	13	9	30	1
154	G00001	f	13	10	34	1
155	G00001	f	14	1	7	3
156	G00001	f	14	2	8	3
157	G00001	f	14	3	13	3
158	G00001	f	14	4	14	3
159	G00001	f	14	5	19	3
160	G00001	f	14	6	20	3
161	G00001	f	14	7	25	3
162	G00001	f	14	8	26	3
163	G00001	f	14	9	33	3
164	G00001	f	14	10	34	3
165	G00001	f	15	1	3	1
166	G00001	f	15	2	4	1
167	G00001	f	15	3	15	1
168	G00001	f	15	4	16	1
169	G00001	f	15	5	19	1
170	G00001	f	15	6	20	1
171	G00001	f	15	7	23	1
172	G00001	f	15	8	27	1
173	G00001	f	15	9	31	1
174	G00001	f	15	10	35	1
175	G00002	f	15	1	11	2
176	G00002	f	15	2	12	2
177	G00002	f	15	5	19	2
178	G00002	f	15	7	22	2
179	G00002	f	15	9	30	2
180	G00002	f	15	11	38	2
181	G00001	f	16	1	9	3
182	G00001	f	16	2	10	3
183	G00001	f	16	3	15	3
184	G00001	f	16	4	16	3
185	G00001	f	16	5	19	3
186	G00001	f	16	6	19	3
187	G00001	f	16	7	21	3
188	G00001	f	16	8	27	3
189	G00001	f	16	9	29	3
190	G00001	f	16	10	35	3
191	G00001	f	17	1	5	1
192	G00001	f	17	2	6	1
193	G00001	f	17	3	17	1
194	G00001	f	17	4	18	1
195	G00001	f	17	5	19	1
196	G00001	f	17	6	19	1
197	G00001	f	17	7	24	1
198	G00001	f	17	8	28	1
199	G00001	f	17	9	32	1
200	G00001	f	17	10	36	1
201	G00001	f	18	1	11	3
202	G00001	f	18	2	12	3
203	G00001	f	18	3	17	3
204	G00001	f	18	4	18	3
205	G00001	f	18	5	19	3
206	G00001	f	18	6	20	3
207	G00001	f	18	7	22	3
208	G00001	f	18	8	28	3
209	G00001	f	18	9	30	3
210	G00001	f	18	10	36	3
211	G00001	f	19	1	7	1
212	G00001	f	19	2	8	1
213	G00001	f	19	3	13	1
214	G00001	f	19	4	14	1
215	G00001	f	19	5	19	1
216	G00001	f	19	6	20	1
217	G00001	f	19	7	25	1
218	G00001	f	19	8	26	1
219	G00001	f	19	9	33	1
220	G00001	f	19	10	34	1
221	G00002	f	19	1	3	2
222	G00002	f	19	2	4	2
223	G00002	f	19	5	19	2
224	G00002	f	19	7	24	2
225	G00002	f	19	9	32	2
226	G00002	f	19	11	40	2
227	G00001	f	20	1	1	3
228	G00001	f	20	2	2	3
229	G00001	f	20	3	13	3
230	G00001	f	20	4	14	3
231	G00001	f	20	5	19	3
232	G00001	f	20	6	19	3
233	G00001	f	20	7	23	3
234	G00001	f	20	8	26	3
235	G00001	f	20	9	31	3
236	G00001	f	20	10	34	3
237	G00001	f	21	1	9	1
238	G00001	f	21	2	10	1
239	G00001	f	21	3	15	1
240	G00001	f	21	4	16	1
241	G00001	f	21	5	19	1
242	G00001	f	21	6	19	1
243	G00001	f	21	7	21	1
244	G00001	f	21	8	27	1
245	G00001	f	21	9	29	1
246	G00001	f	21	10	35	1
247	G00002	f	21	1	5	2
248	G00002	f	21	2	6	2
249	G00002	f	21	5	19	2
250	G00002	f	21	7	25	2
251	G00002	f	21	9	33	2
252	G00002	f	21	11	41	2
253	G00001	f	22	1	3	3
254	G00001	f	22	2	4	3
255	G00001	f	22	3	15	3
256	G00001	f	22	4	16	3
257	G00001	f	22	5	19	3
258	G00001	f	22	6	20	3
259	G00001	f	22	7	24	3
260	G00001	f	22	8	27	3
261	G00001	f	22	9	32	3
262	G00001	f	22	10	35	3
263	G00001	f	23	1	11	1
264	G00001	f	23	2	12	1
265	G00001	f	23	3	17	1
266	G00001	f	23	4	18	1
267	G00001	f	23	5	19	1
268	G00001	f	23	6	20	1
269	G00001	f	23	7	22	1
270	G00001	f	23	8	28	1
271	G00001	f	23	9	30	1
272	G00001	f	23	10	36	1
273	G00001	f	24	1	5	3
274	G00001	f	24	2	6	3
275	G00001	f	24	3	17	3
276	G00001	f	24	4	18	3
277	G00001	f	24	5	19	3
278	G00001	f	24	6	19	3
279	G00001	f	24	7	25	3
280	G00001	f	24	8	28	3
281	G00001	f	24	9	33	3
282	G00001	f	24	10	36	3
283	G00001	f	25	1	1	1
284	G00001	f	25	2	2	1
285	G00001	f	25	3	13	1
286	G00001	f	25	4	14	1
287	G00001	f	25	5	19	1
288	G00001	f	25	6	19	1
289	G00001	f	25	7	23	1
290	G00001	f	25	8	26	1
291	G00001	f	25	9	31	1
292	G00001	f	25	10	34	1
293	G00002	f	25	1	9	2
294	G00002	f	25	2	10	2
295	G00002	f	25	5	19	2
296	G00002	f	25	7	22	2
297	G00002	f	25	9	30	2
298	G00002	f	25	11	38	2
299	G00001	f	26	1	7	3
300	G00001	f	26	2	8	3
301	G00001	f	26	3	13	3
302	G00001	f	26	4	14	3
303	G00001	f	26	5	19	3
304	G00001	f	26	6	20	3
305	G00001	f	26	7	21	3
306	G00001	f	26	8	26	3
307	G00001	f	26	9	29	3
308	G00001	f	26	10	34	3
309	G00001	f	27	1	3	1
310	G00001	f	27	2	4	1
311	G00001	f	27	3	15	1
312	G00001	f	27	4	16	1
313	G00001	f	27	5	19	1
314	G00001	f	27	6	20	1
315	G00001	f	27	7	24	1
316	G00001	f	27	8	27	1
317	G00001	f	27	9	32	1
318	G00001	f	27	10	35	1
319	G00001	f	28	1	9	3
320	G00001	f	28	2	10	3
321	G00001	f	28	3	15	3
322	G00001	f	28	4	16	3
323	G00001	f	28	5	19	3
324	G00001	f	28	6	19	3
325	G00001	f	28	7	22	3
326	G00001	f	28	8	27	3
327	G00001	f	28	9	30	3
328	G00001	f	28	10	35	3
329	G00001	f	29	1	5	1
330	G00001	f	29	2	6	1
331	G00001	f	29	3	17	1
332	G00001	f	29	4	18	1
333	G00001	f	29	5	19	1
334	G00001	f	29	6	19	1
335	G00001	f	29	7	25	1
336	G00001	f	29	8	28	1
337	G00001	f	29	9	33	1
338	G00001	f	29	10	36	1
339	G00002	f	29	1	1	2
340	G00002	f	29	2	2	2
341	G00002	f	29	5	19	2
342	G00002	f	29	7	24	2
343	G00002	f	29	9	32	2
344	G00002	f	29	11	40	2
345	G00001	f	30	1	11	3
346	G00001	f	30	2	12	3
347	G00001	f	30	3	17	3
348	G00001	f	30	4	18	3
349	G00001	f	30	5	19	3
350	G00001	f	30	6	20	3
351	G00001	f	30	7	23	3
352	G00001	f	30	8	28	3
353	G00001	f	30	9	31	3
354	G00001	f	30	10	36	3
355	G00001	f	31	1	7	1
356	G00001	f	31	2	8	1
357	G00001	f	31	3	13	1
358	G00001	f	31	4	14	1
359	G00001	f	31	5	19	1
360	G00001	f	31	6	20	1
361	G00001	f	31	7	21	1
362	G00001	f	31	8	26	1
363	G00001	f	31	9	29	1
364	G00001	f	31	10	34	1
365	G00002	f	31	1	3	2
366	G00002	f	31	2	4	2
367	G00002	f	31	5	19	2
368	G00002	f	31	7	25	2
369	G00002	f	31	9	33	2
370	G00002	f	31	11	41	2
371	G00001	f	32	1	1	3
372	G00001	f	32	2	2	3
373	G00001	f	32	3	13	3
374	G00001	f	32	4	14	3
375	G00001	f	32	5	19	3
376	G00001	f	32	6	19	3
377	G00001	f	32	7	24	3
378	G00001	f	32	8	26	3
379	G00001	f	32	9	32	3
380	G00001	f	32	10	34	3
381	G00001	f	33	1	9	1
382	G00001	f	33	2	10	1
383	G00001	f	33	3	15	1
384	G00001	f	33	4	16	1
385	G00001	f	33	5	19	1
386	G00001	f	33	6	19	1
387	G00001	f	33	7	22	1
388	G00001	f	33	8	27	1
389	G00001	f	33	9	30	1
390	G00001	f	33	10	35	1
391	G00001	f	34	1	3	3
392	G00001	f	34	2	4	3
393	G00001	f	34	3	15	3
394	G00001	f	34	4	16	3
395	G00001	f	34	5	19	3
396	G00001	f	34	6	20	3
397	G00001	f	34	7	25	3
398	G00001	f	34	8	27	3
399	G00001	f	34	9	33	3
400	G00001	f	34	10	35	3
401	G00001	f	35	1	11	1
402	G00001	f	35	2	12	1
403	G00001	f	35	3	17	1
404	G00001	f	35	4	18	1
405	G00001	f	35	5	19	1
406	G00001	f	35	6	20	1
407	G00001	f	35	7	23	1
408	G00001	f	35	8	28	1
409	G00001	f	35	9	31	1
410	G00001	f	35	10	36	1
411	G00002	f	35	1	7	2
412	G00002	f	35	2	8	2
413	G00002	f	35	5	19	2
414	G00002	f	35	7	22	2
415	G00002	f	35	9	30	2
416	G00002	f	35	11	38	2
417	G00001	f	36	1	5	3
418	G00001	f	36	2	6	3
419	G00001	f	36	3	17	3
420	G00001	f	36	4	18	3
421	G00001	f	36	5	19	3
422	G00001	f	36	6	19	3
423	G00001	f	36	7	21	3
424	G00001	f	36	8	28	3
425	G00001	f	36	9	29	3
426	G00001	f	36	10	36	3
427	G00001	f	37	1	1	1
428	G00001	f	37	2	2	1
429	G00001	f	37	3	13	1
430	G00001	f	37	4	14	1
431	G00001	f	37	5	19	1
432	G00001	f	37	6	19	1
433	G00001	f	37	7	24	1
434	G00001	f	37	8	26	1
435	G00001	f	37	9	32	1
436	G00001	f	37	10	34	1
437	G00001	f	38	1	7	3
438	G00001	f	38	2	8	3
439	G00001	f	38	3	13	3
440	G00001	f	38	4	14	3
441	G00001	f	38	5	19	3
442	G00001	f	38	6	20	3
443	G00001	f	38	7	22	3
444	G00001	f	38	8	26	3
445	G00001	f	38	9	30	3
446	G00001	f	38	10	34	3
447	G00001	f	39	1	3	1
448	G00001	f	39	2	4	1
449	G00001	f	39	3	15	1
450	G00001	f	39	4	16	1
451	G00001	f	39	5	19	1
452	G00001	f	39	6	20	1
453	G00001	f	39	7	25	1
454	G00001	f	39	8	27	1
455	G00001	f	39	9	33	1
456	G00001	f	39	10	35	1
457	G00002	f	39	1	11	2
458	G00002	f	39	2	12	2
459	G00002	f	39	5	19	2
460	G00002	f	39	7	24	2
461	G00002	f	39	9	32	2
462	G00002	f	39	11	40	2
463	G00001	f	40	1	9	3
464	G00001	f	40	2	10	3
465	G00001	f	40	3	15	3
466	G00001	f	40	4	16	3
467	G00001	f	40	5	19	3
468	G00001	f	40	6	19	3
469	G00001	f	40	7	23	3
470	G00001	f	40	8	27	3
471	G00001	f	40	9	31	3
472	G00001	f	40	10	35	3
473	G00001	f	41	1	5	1
474	G00001	f	41	2	6	1
475	G00001	f	41	3	17	1
476	G00001	f	41	4	18	1
477	G00001	f	41	5	19	1
478	G00001	f	41	6	19	1
479	G00001	f	41	7	21	1
480	G00001	f	41	8	28	1
481	G00001	f	41	9	29	1
482	G00001	f	41	10	36	1
483	G00002	f	41	1	1	2
484	G00002	f	41	2	2	2
485	G00002	f	41	5	19	2
486	G00002	f	41	7	25	2
487	G00002	f	41	9	33	2
488	G00002	f	41	11	41	2
489	G00001	f	42	1	11	3
490	G00001	f	42	2	12	3
491	G00001	f	42	3	17	3
492	G00001	f	42	4	18	3
493	G00001	f	42	5	19	3
494	G00001	f	42	6	20	3
495	G00001	f	42	7	24	3
496	G00001	f	42	8	28	3
497	G00001	f	42	9	32	3
498	G00001	f	42	10	36	3
499	G00001	f	43	1	7	1
500	G00001	f	43	2	8	1
501	G00001	f	43	3	13	1
502	G00001	f	43	4	14	1
503	G00001	f	43	5	19	1
504	G00001	f	43	6	20	1
505	G00001	f	43	7	22	1
506	G00001	f	43	8	26	1
507	G00001	f	43	9	30	1
508	G00001	f	43	10	34	1
509	G00001	f	44	1	1	3
510	G00001	f	44	2	2	3
511	G00001	f	44	3	13	3
512	G00001	f	44	4	14	3
513	G00001	f	44	5	19	3
514	G00001	f	44	6	19	3
515	G00001	f	44	7	25	3
516	G00001	f	44	8	26	3
517	G00001	f	44	9	33	3
518	G00001	f	44	10	34	3
519	G00001	f	45	1	9	1
520	G00001	f	45	2	10	1
521	G00001	f	45	3	15	1
522	G00001	f	45	4	16	1
523	G00001	f	45	5	19	1
524	G00001	f	45	6	19	1
525	G00001	f	45	7	23	1
526	G00001	f	45	8	27	1
527	G00001	f	45	9	31	1
528	G00001	f	45	10	35	1
529	G00002	f	45	1	5	2
530	G00002	f	45	2	6	2
531	G00002	f	45	5	19	2
532	G00002	f	45	7	22	2
533	G00002	f	45	9	30	2
534	G00002	f	45	11	38	2
535	G00001	f	46	1	3	3
536	G00001	f	46	2	4	3
537	G00001	f	46	3	15	3
538	G00001	f	46	4	16	3
539	G00001	f	46	5	19	3
540	G00001	f	46	6	20	3
541	G00001	f	46	7	21	3
542	G00001	f	46	8	27	3
543	G00001	f	46	9	29	3
544	G00001	f	46	10	35	3
545	G00001	f	47	1	11	1
546	G00001	f	47	2	12	1
547	G00001	f	47	3	17	1
548	G00001	f	47	4	18	1
549	G00001	f	47	5	19	1
550	G00001	f	47	6	20	1
551	G00001	f	47	7	24	1
552	G00001	f	47	8	28	1
553	G00001	f	47	9	32	1
554	G00001	f	47	10	36	1
555	G00001	f	48	1	5	3
556	G00001	f	48	2	6	3
557	G00001	f	48	3	17	3
558	G00001	f	48	4	18	3
559	G00001	f	48	5	19	3
560	G00001	f	48	6	19	3
561	G00001	f	48	7	22	3
562	G00001	f	48	8	28	3
563	G00001	f	48	9	30	3
564	G00001	f	48	10	36	3
565	G00001	f	49	1	1	1
566	G00001	f	49	2	2	1
567	G00001	f	49	3	13	1
568	G00001	f	49	4	14	1
569	G00001	f	49	5	19	1
570	G00001	f	49	6	19	1
571	G00001	f	49	7	25	1
572	G00001	f	49	8	26	1
573	G00001	f	49	9	33	1
574	G00001	f	49	10	34	1
575	G00002	f	49	1	9	2
576	G00002	f	49	2	10	2
577	G00002	f	49	5	19	2
578	G00002	f	49	7	24	2
579	G00002	f	49	9	32	2
580	G00002	f	49	11	40	2
581	G00001	f	50	1	7	3
582	G00001	f	50	2	8	3
583	G00001	f	50	3	13	3
584	G00001	f	50	4	14	3
585	G00001	f	50	5	19	3
586	G00001	f	50	6	20	3
587	G00001	f	50	7	23	3
588	G00001	f	50	8	26	3
589	G00001	f	50	9	31	3
590	G00001	f	50	10	34	3
591	G00001	f	51	1	3	1
592	G00001	f	51	2	4	1
593	G00001	f	51	3	15	1
594	G00001	f	51	4	16	1
595	G00001	f	51	5	19	1
596	G00001	f	51	6	20	1
597	G00001	f	51	7	21	1
598	G00001	f	51	8	27	1
599	G00001	f	51	9	29	1
600	G00001	f	51	10	35	1
601	G00002	f	51	1	11	2
602	G00002	f	51	2	12	2
603	G00002	f	51	5	19	2
604	G00002	f	51	7	25	2
605	G00002	f	51	9	33	2
606	G00002	f	51	11	41	2
607	G00001	f	52	1	9	3
608	G00001	f	52	2	10	3
609	G00001	f	52	3	15	3
610	G00001	f	52	4	16	3
611	G00001	f	52	5	19	3
612	G00001	f	52	6	19	3
613	G00001	f	52	7	24	3
614	G00001	f	52	8	27	3
615	G00001	f	52	9	32	3
616	G00001	f	52	10	35	3
617	G00001	f	53	1	5	1
618	G00001	f	53	2	6	1
619	G00001	f	53	3	17	1
620	G00001	f	53	4	18	1
621	G00001	f	53	5	19	1
622	G00001	f	53	6	19	1
623	G00001	f	53	7	22	1
624	G00001	f	53	8	28	1
625	G00001	f	53	9	30	1
626	G00001	f	53	10	36	1
627	G00001	f	54	1	11	3
628	G00001	f	54	2	12	3
629	G00001	f	54	3	17	3
630	G00001	f	54	4	18	3
631	G00001	f	54	5	19	3
632	G00001	f	54	6	20	3
633	G00001	f	54	7	25	3
634	G00001	f	54	8	28	3
635	G00001	f	54	9	33	3
636	G00001	f	54	10	36	3
637	G00001	f	55	1	7	1
638	G00001	f	55	2	8	1
639	G00001	f	55	3	13	1
640	G00001	f	55	4	14	1
641	G00001	f	55	5	19	1
642	G00001	f	55	6	20	1
643	G00001	f	55	7	23	1
644	G00001	f	55	8	26	1
645	G00001	f	55	9	31	1
646	G00001	f	55	10	34	1
647	G00002	f	55	1	3	2
648	G00002	f	55	2	4	2
649	G00002	f	55	5	19	2
650	G00002	f	55	7	22	2
651	G00002	f	55	9	30	2
652	G00002	f	55	11	38	2
653	G00001	f	56	1	1	3
654	G00001	f	56	2	2	3
655	G00001	f	56	3	13	3
656	G00001	f	56	4	14	3
657	G00001	f	56	5	19	3
658	G00001	f	56	6	19	3
659	G00001	f	56	7	21	3
660	G00001	f	56	8	26	3
661	G00001	f	56	9	29	3
662	G00001	f	56	10	34	3
663	G00001	f	57	1	\N	1
664	G00001	f	57	2	\N	1
665	G00001	f	57	3	\N	1
666	G00001	f	57	4	\N	1
667	G00001	f	57	5	\N	1
668	G00001	f	57	6	\N	1
669	G00001	f	57	7	\N	1
670	G00001	f	57	8	\N	1
671	G00001	f	57	9	\N	1
672	G00001	f	57	10	\N	1
673	G00001	f	58	1	\N	3
674	G00001	f	58	2	\N	3
675	G00001	f	58	3	\N	3
676	G00001	f	58	4	\N	3
677	G00001	f	58	5	\N	3
678	G00001	f	58	6	\N	3
679	G00001	f	58	7	\N	3
680	G00001	f	58	8	\N	3
681	G00001	f	58	9	\N	3
682	G00001	f	58	10	\N	3
683	G00001	f	59	1	\N	1
684	G00001	f	59	2	\N	1
685	G00001	f	59	3	\N	1
686	G00001	f	59	4	\N	1
687	G00001	f	59	5	\N	1
688	G00001	f	59	6	\N	1
689	G00001	f	59	7	\N	1
690	G00001	f	59	8	\N	1
691	G00001	f	59	9	\N	1
692	G00001	f	59	10	\N	1
693	G00002	f	59	1	\N	2
694	G00002	f	59	2	\N	2
695	G00002	f	59	5	\N	2
696	G00002	f	59	7	\N	2
697	G00002	f	59	9	\N	2
698	G00002	f	59	11	\N	2
699	G00001	f	60	1	\N	3
700	G00001	f	60	2	\N	3
701	G00001	f	60	3	\N	3
702	G00001	f	60	4	\N	3
703	G00001	f	60	5	\N	3
704	G00001	f	60	6	\N	3
705	G00001	f	60	7	\N	3
706	G00001	f	60	8	\N	3
707	G00001	f	60	9	\N	3
708	G00001	f	60	10	\N	3
719	G00001	f	62	1	1	5
720	G00001	f	62	2	2	5
721	G00001	f	62	3	13	5
722	G00001	f	62	4	14	5
723	G00001	f	62	5	19	5
724	G00001	f	62	6	19	5
725	G00001	f	62	7	21	5
726	G00001	f	62	8	26	5
727	G00001	f	62	9	29	5
728	G00001	f	62	10	34	5
729	G00001	f	63	1	3	5
730	G00001	f	63	2	4	5
731	G00001	f	63	3	15	5
732	G00001	f	63	4	16	5
733	G00001	f	63	5	19	5
734	G00001	f	63	6	20	5
735	G00001	f	63	7	22	5
736	G00001	f	63	8	27	5
737	G00001	f	63	9	30	5
738	G00001	f	63	10	35	5
739	G00001	f	64	1	5	5
740	G00001	f	64	2	6	5
741	G00001	f	64	3	17	5
742	G00001	f	64	4	18	5
743	G00001	f	64	5	19	5
744	G00001	f	64	6	19	5
745	G00001	f	64	7	23	5
746	G00001	f	64	8	28	5
747	G00001	f	64	9	31	5
748	G00001	f	64	10	36	5
749	G00001	f	65	1	7	5
750	G00001	f	65	2	8	5
751	G00001	f	65	3	13	5
752	G00001	f	65	4	14	5
753	G00001	f	65	5	19	5
754	G00001	f	65	6	20	5
755	G00001	f	65	7	24	5
756	G00001	f	65	8	26	5
757	G00001	f	65	9	32	5
758	G00001	f	65	10	34	5
759	G00001	f	66	1	9	5
760	G00001	f	66	2	10	5
761	G00001	f	66	3	15	5
762	G00001	f	66	4	16	5
763	G00001	f	66	5	19	5
764	G00001	f	66	6	19	5
765	G00001	f	66	7	25	5
766	G00001	f	66	8	27	5
767	G00001	f	66	9	33	5
768	G00001	f	66	10	35	5
769	G00001	f	67	1	11	5
770	G00001	f	67	2	12	5
771	G00001	f	67	3	17	5
772	G00001	f	67	4	18	5
773	G00001	f	67	5	19	5
774	G00001	f	67	6	20	5
775	G00001	f	67	7	21	5
776	G00001	f	67	8	28	5
777	G00001	f	67	9	29	5
778	G00001	f	67	10	36	5
779	G00001	f	68	1	1	5
780	G00001	f	68	2	2	5
781	G00001	f	68	3	13	5
782	G00001	f	68	4	14	5
783	G00001	f	68	5	19	5
784	G00001	f	68	6	19	5
785	G00001	f	68	7	22	5
786	G00001	f	68	8	26	5
787	G00001	f	68	9	30	5
788	G00001	f	68	10	34	5
789	G00001	f	69	1	3	5
790	G00001	f	69	2	4	5
791	G00001	f	69	3	15	5
792	G00001	f	69	4	16	5
793	G00001	f	69	5	19	5
794	G00001	f	69	6	20	5
795	G00001	f	69	7	23	5
796	G00001	f	69	8	27	5
797	G00001	f	69	9	31	5
798	G00001	f	69	10	35	5
799	G00001	f	70	1	5	5
800	G00001	f	70	2	6	5
801	G00001	f	70	3	17	5
802	G00001	f	70	4	18	5
803	G00001	f	70	5	19	5
804	G00001	f	70	6	19	5
805	G00001	f	70	7	24	5
806	G00001	f	70	8	28	5
807	G00001	f	70	9	32	5
808	G00001	f	70	10	36	5
809	G00001	f	71	1	7	5
810	G00001	f	71	2	8	5
811	G00001	f	71	3	13	5
812	G00001	f	71	4	14	5
813	G00001	f	71	5	19	5
814	G00001	f	71	6	20	5
815	G00001	f	71	7	25	5
816	G00001	f	71	8	26	5
817	G00001	f	71	9	33	5
818	G00001	f	71	10	34	5
819	G00001	f	72	1	9	5
820	G00001	f	72	2	10	5
821	G00001	f	72	3	15	5
822	G00001	f	72	4	16	5
823	G00001	f	72	5	19	5
824	G00001	f	72	6	19	5
825	G00001	f	72	7	21	5
826	G00001	f	72	8	27	5
827	G00001	f	72	9	29	5
828	G00001	f	72	10	35	5
829	G00001	f	73	1	11	5
830	G00001	f	73	2	12	5
831	G00001	f	73	3	17	5
832	G00001	f	73	4	18	5
833	G00001	f	73	5	19	5
834	G00001	f	73	6	20	5
835	G00001	f	73	7	22	5
836	G00001	f	73	8	28	5
837	G00001	f	73	9	30	5
838	G00001	f	73	10	36	5
839	G00001	f	74	1	1	5
840	G00001	f	74	2	2	5
841	G00001	f	74	3	13	5
842	G00001	f	74	4	14	5
843	G00001	f	74	5	19	5
844	G00001	f	74	6	19	5
845	G00001	f	74	7	23	5
846	G00001	f	74	8	26	5
847	G00001	f	74	9	31	5
848	G00001	f	74	10	34	5
849	G00001	f	75	1	3	5
850	G00001	f	75	2	4	5
851	G00001	f	75	3	15	5
852	G00001	f	75	4	16	5
853	G00001	f	75	5	19	5
854	G00001	f	75	6	20	5
855	G00001	f	75	7	24	5
856	G00001	f	75	8	27	5
857	G00001	f	75	9	32	5
858	G00001	f	75	10	35	5
859	G00001	f	76	1	5	5
860	G00001	f	76	2	6	5
861	G00001	f	76	3	17	5
862	G00001	f	76	4	18	5
863	G00001	f	76	5	19	5
864	G00001	f	76	6	19	5
865	G00001	f	76	7	25	5
866	G00001	f	76	8	28	5
867	G00001	f	76	9	33	5
868	G00001	f	76	10	36	5
869	G00001	f	77	1	7	5
870	G00001	f	77	2	8	5
871	G00001	f	77	3	13	5
872	G00001	f	77	4	14	5
873	G00001	f	77	5	19	5
874	G00001	f	77	6	20	5
875	G00001	f	77	7	21	5
876	G00001	f	77	8	26	5
877	G00001	f	77	9	29	5
878	G00001	f	77	10	34	5
879	G00001	f	78	1	9	5
880	G00001	f	78	2	10	5
881	G00001	f	78	3	15	5
882	G00001	f	78	4	16	5
883	G00001	f	78	5	19	5
884	G00001	f	78	6	19	5
885	G00001	f	78	7	22	5
886	G00001	f	78	8	27	5
887	G00001	f	78	9	30	5
888	G00001	f	78	10	35	5
889	G00001	f	79	1	11	5
890	G00001	f	79	2	12	5
891	G00001	f	79	3	17	5
892	G00001	f	79	4	18	5
893	G00001	f	79	5	19	5
894	G00001	f	79	6	20	5
895	G00001	f	79	7	23	5
896	G00001	f	79	8	28	5
897	G00001	f	79	9	31	5
898	G00001	f	79	10	36	5
899	G00001	f	80	1	1	5
900	G00001	f	80	2	2	5
901	G00001	f	80	3	13	5
902	G00001	f	80	4	14	5
903	G00001	f	80	5	19	5
904	G00001	f	80	6	19	5
905	G00001	f	80	7	24	5
906	G00001	f	80	8	26	5
907	G00001	f	80	9	32	5
908	G00001	f	80	10	34	5
909	G00001	f	81	1	3	5
910	G00001	f	81	2	4	5
911	G00001	f	81	3	15	5
912	G00001	f	81	4	16	5
913	G00001	f	81	5	19	5
914	G00001	f	81	6	20	5
915	G00001	f	81	7	25	5
916	G00001	f	81	8	27	5
917	G00001	f	81	9	33	5
918	G00001	f	81	10	35	5
919	G00001	f	82	1	5	5
920	G00001	f	82	2	6	5
921	G00001	f	82	3	17	5
922	G00001	f	82	4	18	5
923	G00001	f	82	5	19	5
924	G00001	f	82	6	19	5
925	G00001	f	82	7	21	5
926	G00001	f	82	8	28	5
927	G00001	f	82	9	29	5
928	G00001	f	82	10	36	5
929	G00001	f	83	1	7	5
930	G00001	f	83	2	8	5
931	G00001	f	83	3	13	5
932	G00001	f	83	4	14	5
933	G00001	f	83	5	19	5
934	G00001	f	83	6	20	5
935	G00001	f	83	7	22	5
936	G00001	f	83	8	26	5
937	G00001	f	83	9	30	5
938	G00001	f	83	10	34	5
939	G00001	f	84	1	9	5
940	G00001	f	84	2	10	5
941	G00001	f	84	3	15	5
942	G00001	f	84	4	16	5
943	G00001	f	84	5	19	5
944	G00001	f	84	6	19	5
945	G00001	f	84	7	23	5
946	G00001	f	84	8	27	5
947	G00001	f	84	9	31	5
948	G00001	f	84	10	35	5
949	G00001	f	85	1	11	5
950	G00001	f	85	2	12	5
951	G00001	f	85	3	17	5
952	G00001	f	85	4	18	5
953	G00001	f	85	5	19	5
954	G00001	f	85	6	20	5
955	G00001	f	85	7	24	5
956	G00001	f	85	8	28	5
957	G00001	f	85	9	32	5
958	G00001	f	85	10	36	5
959	G00001	f	86	1	1	5
960	G00001	f	86	2	2	5
961	G00001	f	86	3	13	5
962	G00001	f	86	4	14	5
963	G00001	f	86	5	19	5
964	G00001	f	86	6	19	5
965	G00001	f	86	7	25	5
966	G00001	f	86	8	26	5
967	G00001	f	86	9	33	5
968	G00001	f	86	10	34	5
\.


--
-- Data for Name: menu_cell_history; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.menu_cell_history (id, menu_cell_id, old_dish_id, new_dish_id, changed_by_id, changed_at) FROM stdin;
\.


--
-- Data for Name: notification_outbox; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.notification_outbox (id, event_type, recipient_email, attempts, sent_at, user_account_id, subject, body, last_error, dedupe_key, attachment_file_key, attachment_name, in_app, link_path, read_at, created_at, next_attempt_at) FROM stdin;
1	ACCOUNT_ACTIVATION	congty.demo@example.test	0	2026-11-23 17:03:50.790655+07	2	Kích hoạt tài khoản doanh nghiệp	<!DOCTYPE html>\r\n<html lang="vi">\r\n<body style="font-family: Arial, sans-serif; line-height: 1.5;">\r\n<p>Xin chào <span>Nguyễn Minh</span>,</p>\r\n<p>Bạn đã đăng ký tài khoản <span>doanh nghiệp</span>\r\n  <strong>Công ty An Phát (Demo)</strong>\r\n  trên nền tảng suất ăn doanh nghiệp.</p>\r\n<p>Bấm vào link dưới đây để kích hoạt tài khoản. Link có hiệu lực trong 24 giờ.</p>\r\n<p><a href="http://localhost:5173/activate?token=Nln5N6SwP3nIqYk_U27SMy6w7nFmZOANZd4xp3Bw8bI">http://localhost:5173/activate?token=Nln5N6SwP3nIqYk_U27SMy6w7nFmZOANZd4xp3Bw8bI</a></p>\r\n<p>Nếu bạn không đăng ký, vui lòng bỏ qua email này.</p>\r\n</body>\r\n</html>\r\n	\N	ACCOUNT_ACTIVATION:1	\N	\N	f	\N	\N	2026-11-28 10:03:45.145387+07	\N
2	ACCOUNT_ACTIVATION	bep.demo@example.test	0	2026-11-23 17:03:50.808417+07	3	Kích hoạt tài khoản nhà cung cấp	<!DOCTYPE html>\r\n<html lang="vi">\r\n<body style="font-family: Arial, sans-serif; line-height: 1.5;">\r\n<p>Xin chào <span>Trần Hoa</span>,</p>\r\n<p>Bạn đã đăng ký tài khoản <span>nhà cung cấp</span>\r\n  <strong>Công ty Bếp Phúc Lộc (Demo)</strong>\r\n  trên nền tảng suất ăn doanh nghiệp.</p>\r\n<p>Bấm vào link dưới đây để kích hoạt tài khoản. Link có hiệu lực trong 24 giờ.</p>\r\n<p><a href="http://localhost:5173/activate?token=5GrcihSsw-LuxlImJeOJLzhQoHaH5RU6ZDyg3QUrKMc">http://localhost:5173/activate?token=5GrcihSsw-LuxlImJeOJLzhQoHaH5RU6ZDyg3QUrKMc</a></p>\r\n<p>Nếu bạn không đăng ký, vui lòng bỏ qua email này.</p>\r\n</body>\r\n</html>\r\n	\N	ACCOUNT_ACTIVATION:2	\N	\N	f	\N	\N	2026-11-28 10:03:45.145387+07	\N
3	SUPPLIER_VERIFICATION_REQUEST	admin@ecatering.local	0	2026-11-23 17:03:50.826448+07	1	Yêu cầu xác minh nhà cung cấp mới	<!DOCTYPE html>\r\n<html lang="vi">\r\n<body style="font-family: Arial, sans-serif; line-height: 1.5;">\r\n<p>Xin chào <span>Quản trị nền tảng</span>,</p>\r\n<p>Nhà cung cấp <strong>Công ty Bếp Phúc Lộc (Demo)</strong>\r\n  (mã số thuế <span>0800001011</span>)\r\n  <span>vừa kích hoạt tài khoản và đang chờ xác minh.</span></p>\r\n<p>Vui lòng đăng nhập trang quản trị nền tảng để xem giấy chứng nhận đăng ký kinh doanh và xác minh nhà cung cấp.</p>\r\n</body>\r\n</html>\r\n	\N	SUPPLIER_VERIFICATION_REQUEST:1:1	\N	\N	f	\N	\N	2026-11-28 10:03:45.145387+07	\N
4	SUPPLIER_VERIFIED	bep.demo@example.test	0	2026-11-23 17:03:50.842863+07	3	Tài khoản nhà cung cấp đã được xác minh	<!DOCTYPE html>\r\n<html lang="vi">\r\n<body style="font-family: Arial, sans-serif; line-height: 1.5;">\r\n<p>Xin chào <span>Trần Hoa</span>,</p>\r\n<p>Tài khoản đã được xác minh và hiện trên trang tìm kiếm.</p>\r\n</body>\r\n</html>\r\n	\N	SUPPLIER_VERIFIED:1:3	\N	\N	f	\N	\N	2026-11-28 10:03:45.145387+07	\N
5	INVITATION_RECEIVED	bep.demo@example.test	0	2026-11-23 17:03:50.860584+07	3	Lời mời hợp tác mới từ Công ty An Phát (Demo)	<!DOCTYPE html>\r\n<html lang="vi">\r\n<body style="font-family: Arial, sans-serif; line-height: 1.5;">\r\n<p>Xin chào <span>Trần Hoa</span>,</p>\r\n<p>Doanh nghiệp <strong>Công ty An Phát (Demo)</strong> đã gửi lời mời hợp tác tới bạn.</p>\r\n<p><a href="http://localhost:5173/supplier/invitations/1">http://localhost:5173/supplier/invitations/1</a></p>\r\n</body>\r\n</html>\r\n	\N	INVITATION_RECEIVED:1:3	\N	\N	f	\N	\N	2026-11-28 10:03:45.145387+07	\N
6	SHIFT_CLOSED	bep.demo@example.test	1	2026-11-27 15:00:00+07	3	Đã chốt ca Tối 27/11	Đã chốt ca Tối 27/11.	\N	seed:1	\N	\N	t	/supplier/orders	\N	2026-11-27 15:00:00+07	\N
7	INVITATION_SENT	bep.demo@example.test	1	2026-11-26 08:00:00+07	3	Công ty CP May mặc Phương Đông gửi lời mời hợp tác	Lời mời mới.	\N	seed:2	\N	\N	t	/supplier/invitations	\N	2026-11-26 08:00:00+07	\N
8	ORDER_DELIVERED	congty.demo@example.test	1	2026-11-27 17:20:00+07	2	Đơn HĐ-2026-0001-20261127-02 đã giao, vui lòng xác nhận số suất nhận	Vui lòng xác nhận.	\N	seed:3	\N	\N	t	/company/orders	\N	2026-11-27 17:20:00+07	\N
9	STATEMENT_SENT	congty.demo@example.test	1	2026-11-23 09:00:00+07	2	Bảng kê BK-2026-00003 đã được gửi	Hạn thanh toán 29/11/2026.	\N	seed:4	\N	\N	t	/company/statements	\N	2026-11-23 09:00:00+07	\N
10	ORDER_OVERDUE	bep.demo@example.test	0	2026-11-28 10:11:21.264416+07	3	Còn 2 đơn chưa hoàn thành: HĐ-2026-0001-20261127-01, HĐ-2026-0001-20261127-02.	<!DOCTYPE html>\r\n<html lang="vi">\r\n<body style="font-family: Arial, sans-serif; line-height: 1.5;">\r\n<p>Xin chào <span>Trần Hoa</span>,</p>\r\n<p>Còn 2 đơn chưa hoàn thành: HĐ-2026-0001-20261127-01, HĐ-2026-0001-20261127-02.</p>\r\n\r\n<p><a href="http://localhost:5173/supplier/orders">http://localhost:5173/supplier/orders</a></p>\r\n</body>\r\n</html>\r\n	\N	ORDER_OVERDUE:2026-11-28:3	\N	\N	t	/supplier/orders	\N	2026-11-28 10:11:19.991535+07	\N
11	ORDER_OVERDUE	congty.demo@example.test	0	2026-11-28 10:11:21.354836+07	2	Còn 2 đơn chưa hoàn thành: HĐ-2026-0001-20261127-01, HĐ-2026-0001-20261127-02.	<!DOCTYPE html>\r\n<html lang="vi">\r\n<body style="font-family: Arial, sans-serif; line-height: 1.5;">\r\n<p>Xin chào <span>Nguyễn Minh</span>,</p>\r\n<p>Còn 2 đơn chưa hoàn thành: HĐ-2026-0001-20261127-01, HĐ-2026-0001-20261127-02.</p>\r\n\r\n<p><a href="http://localhost:5173/company/orders">http://localhost:5173/company/orders</a></p>\r\n</body>\r\n</html>\r\n	\N	ORDER_OVERDUE:2026-11-28:2	\N	\N	t	/company/orders	\N	2026-11-28 10:11:19.991535+07	\N
13	ORDER_OVERDUE	congty.demo@example.test	5	\N	2	Còn 2 đơn chưa hoàn thành: HĐ-2026-0001-20261127-01, HĐ-2026-0001-20261127-02.	<!DOCTYPE html>\r\n<html lang="vi">\r\n<body style="font-family: Arial, sans-serif; line-height: 1.5;">\r\n<p>Xin chào <span>Nguyễn Minh</span>,</p>\r\n<p>Còn 2 đơn chưa hoàn thành: HĐ-2026-0001-20261127-01, HĐ-2026-0001-20261127-02.</p>\r\n\r\n<p><a href="http://localhost:5173/company/orders">http://localhost:5173/company/orders</a></p>\r\n</body>\r\n</html>\r\n	Mail server connection failed. Failed messages: org.eclipse.angus.mail.util.MailConnectException: Couldn't connect to host, port: localhost, 1025; timeout -1;\n  nested exception is:\n\tjava.net.ConnectException: Connection refused: connect	ORDER_OVERDUE:2026-11-29:2	\N	\N	t	/company/orders	\N	2026-11-29 11:47:36.58904+07	2026-11-29 12:03:12.563368+07
12	ORDER_OVERDUE	bep.demo@example.test	5	\N	3	Còn 2 đơn chưa hoàn thành: HĐ-2026-0001-20261127-01, HĐ-2026-0001-20261127-02.	<!DOCTYPE html>\r\n<html lang="vi">\r\n<body style="font-family: Arial, sans-serif; line-height: 1.5;">\r\n<p>Xin chào <span>Trần Hoa</span>,</p>\r\n<p>Còn 2 đơn chưa hoàn thành: HĐ-2026-0001-20261127-01, HĐ-2026-0001-20261127-02.</p>\r\n\r\n<p><a href="http://localhost:5173/supplier/orders">http://localhost:5173/supplier/orders</a></p>\r\n</body>\r\n</html>\r\n	Mail server connection failed. Failed messages: org.eclipse.angus.mail.util.MailConnectException: Couldn't connect to host, port: localhost, 1025; timeout -1;\n  nested exception is:\n\tjava.net.ConnectException: Connection refused: connect	ORDER_OVERDUE:2026-11-29:3	\N	\N	t	/supplier/orders	\N	2026-11-29 11:47:36.58904+07	2026-11-29 12:03:12.563368+07
\.


--
-- Data for Name: order_line; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.order_line (id, package_code, package_name, portion_name, dish_code, dish_name, unit_price, ordered_qty, delivered_qty, accepted_qty, shortage_reason, meal_order_id, line_type) FROM stdin;
1	G00001	Suất thường	Phần mặn	\N	\N	35000	30	30	30	\N	1	PORTION
2	G00001	Suất thường	Phần chay	\N	\N	35000	7	7	7	\N	1	PORTION
3	G00002	Suất cao cấp	Phần mặn	\N	\N	45000	12	12	12	\N	1	PORTION
4	G00001	Suất thường	Phần chay	M00013	Đậu hũ sốt cà chua	\N	3	\N	\N	\N	1	DISH
5	G00001	Suất thường	Phần chay	M00014	Nấm kho tiêu	\N	4	\N	\N	\N	1	DISH
6	G00001	Suất thường	Phần chay	M00019	Cơm trắng	\N	7	\N	\N	\N	1	DISH
7	G00001	Suất thường	Phần chay	M00026	Canh rau củ chay	\N	7	\N	\N	\N	1	DISH
8	G00001	Suất thường	Phần chay	M00034	Rau củ xào thập cẩm	\N	7	\N	\N	\N	1	DISH
9	G00001	Suất thường	Phần mặn	M00001	Gà kho gừng	\N	15	\N	\N	\N	1	DISH
10	G00001	Suất thường	Phần mặn	M00002	Cá basa kho tộ	\N	15	\N	\N	\N	1	DISH
11	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	30	\N	\N	\N	1	DISH
12	G00001	Suất thường	Phần mặn	M00021	Canh chua cá	\N	30	\N	\N	\N	1	DISH
13	G00001	Suất thường	Phần mặn	M00029	Rau muống xào tỏi	\N	30	\N	\N	\N	1	DISH
14	G00002	Suất cao cấp	Phần mặn	M00009	Vịt kho gừng	\N	12	\N	\N	\N	1	DISH
15	G00002	Suất cao cấp	Phần mặn	M00010	Cá lóc kho tiêu	\N	12	\N	\N	\N	1	DISH
16	G00002	Suất cao cấp	Phần mặn	M00019	Cơm trắng	\N	12	\N	\N	\N	1	DISH
17	G00002	Suất cao cấp	Phần mặn	M00025	Canh cải thịt bằm	\N	12	\N	\N	\N	1	DISH
18	G00002	Suất cao cấp	Phần mặn	M00033	Đậu que xào thịt bò	\N	12	\N	\N	\N	1	DISH
19	G00002	Suất cao cấp	Phần mặn	M00041	Thanh long	\N	12	\N	\N	\N	1	DISH
20	G00001	Suất thường	Phần mặn	\N	\N	35000	12	12	12	\N	2	PORTION
21	G00001	Suất thường	Phần chay	\N	\N	35000	3	3	3	\N	2	PORTION
22	G00001	Suất thường	Phần chay	M00013	Đậu hũ sốt cà chua	\N	3	\N	\N	\N	2	DISH
23	G00001	Suất thường	Phần chay	M00020	Cơm gạo lứt	\N	3	\N	\N	\N	2	DISH
24	G00001	Suất thường	Phần chay	M00026	Canh rau củ chay	\N	3	\N	\N	\N	2	DISH
25	G00001	Suất thường	Phần chay	M00034	Rau củ xào thập cẩm	\N	3	\N	\N	\N	2	DISH
26	G00001	Suất thường	Phần mặn	M00007	Tôm rim thịt	\N	5	\N	\N	\N	2	DISH
27	G00001	Suất thường	Phần mặn	M00008	Bò kho	\N	7	\N	\N	\N	2	DISH
28	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	12	\N	\N	\N	2	DISH
29	G00001	Suất thường	Phần mặn	M00024	Canh khổ qua nhồi thịt	\N	12	\N	\N	\N	2	DISH
30	G00001	Suất thường	Phần mặn	M00032	Su su xào trứng	\N	12	\N	\N	\N	2	DISH
31	G00001	Suất thường	Phần mặn	\N	\N	35000	40	40	40	\N	3	PORTION
32	G00001	Suất thường	Phần chay	\N	\N	35000	9	9	9	\N	3	PORTION
33	G00001	Suất thường	Phần chay	M00015	Chả chay kho	\N	5	\N	\N	\N	3	DISH
34	G00001	Suất thường	Phần chay	M00016	Đậu hũ non chiên sả	\N	4	\N	\N	\N	3	DISH
35	G00001	Suất thường	Phần chay	M00020	Cơm gạo lứt	\N	9	\N	\N	\N	3	DISH
36	G00001	Suất thường	Phần chay	M00027	Canh nấm chay	\N	9	\N	\N	\N	3	DISH
37	G00001	Suất thường	Phần chay	M00035	Bông cải xào nấm	\N	9	\N	\N	\N	3	DISH
38	G00001	Suất thường	Phần mặn	M00003	Thịt kho trứng	\N	20	\N	\N	\N	3	DISH
39	G00001	Suất thường	Phần mặn	M00004	Sườn ram mặn	\N	20	\N	\N	\N	3	DISH
40	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	40	\N	\N	\N	3	DISH
41	G00001	Suất thường	Phần mặn	M00022	Canh bí đỏ thịt bằm	\N	40	\N	\N	\N	3	DISH
42	G00001	Suất thường	Phần mặn	M00030	Cải thìa xào nấm	\N	40	\N	\N	\N	3	DISH
43	G00001	Suất thường	Phần mặn	\N	\N	35000	11	11	11	\N	4	PORTION
44	G00001	Suất thường	Phần chay	\N	\N	35000	3	3	3	\N	4	PORTION
45	G00001	Suất thường	Phần chay	M00015	Chả chay kho	\N	2	\N	\N	\N	4	DISH
46	G00001	Suất thường	Phần chay	M00016	Đậu hũ non chiên sả	\N	1	\N	\N	\N	4	DISH
47	G00001	Suất thường	Phần chay	M00019	Cơm trắng	\N	3	\N	\N	\N	4	DISH
48	G00001	Suất thường	Phần chay	M00027	Canh nấm chay	\N	3	\N	\N	\N	4	DISH
49	G00001	Suất thường	Phần chay	M00035	Bông cải xào nấm	\N	3	\N	\N	\N	4	DISH
50	G00001	Suất thường	Phần mặn	M00009	Vịt kho gừng	\N	5	\N	\N	\N	4	DISH
51	G00001	Suất thường	Phần mặn	M00010	Cá lóc kho tiêu	\N	6	\N	\N	\N	4	DISH
52	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	11	\N	\N	\N	4	DISH
53	G00001	Suất thường	Phần mặn	M00025	Canh cải thịt bằm	\N	11	\N	\N	\N	4	DISH
54	G00001	Suất thường	Phần mặn	M00033	Đậu que xào thịt bò	\N	11	\N	\N	\N	4	DISH
55	G00001	Suất thường	Phần mặn	\N	\N	35000	31	31	31	\N	5	PORTION
56	G00001	Suất thường	Phần chay	\N	\N	35000	7	7	7	\N	5	PORTION
57	G00002	Suất cao cấp	Phần mặn	\N	\N	45000	12	12	12	\N	5	PORTION
58	G00001	Suất thường	Phần chay	M00017	Mì căn xào sả ớt	\N	3	\N	\N	\N	5	DISH
59	G00001	Suất thường	Phần chay	M00018	Gà chay rim	\N	4	\N	\N	\N	5	DISH
60	G00001	Suất thường	Phần chay	M00019	Cơm trắng	\N	7	\N	\N	\N	5	DISH
61	G00001	Suất thường	Phần chay	M00028	Canh bí đao chay	\N	7	\N	\N	\N	5	DISH
62	G00001	Suất thường	Phần chay	M00036	Giá đỗ xào hẹ	\N	7	\N	\N	\N	5	DISH
63	G00001	Suất thường	Phần mặn	M00005	Cá thu sốt cà	\N	16	\N	\N	\N	5	DISH
64	G00001	Suất thường	Phần mặn	M00006	Gà chiên nước mắm	\N	15	\N	\N	\N	5	DISH
65	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	31	\N	\N	\N	5	DISH
66	G00001	Suất thường	Phần mặn	M00023	Canh rau ngót thịt bằm	\N	31	\N	\N	\N	5	DISH
67	G00001	Suất thường	Phần mặn	M00031	Bắp cải xào cà chua	\N	31	\N	\N	\N	5	DISH
68	G00002	Suất cao cấp	Phần mặn	M00001	Gà kho gừng	\N	12	\N	\N	\N	5	DISH
69	G00002	Suất cao cấp	Phần mặn	M00002	Cá basa kho tộ	\N	12	\N	\N	\N	5	DISH
70	G00002	Suất cao cấp	Phần mặn	M00019	Cơm trắng	\N	12	\N	\N	\N	5	DISH
71	G00002	Suất cao cấp	Phần mặn	M00022	Canh bí đỏ thịt bằm	\N	12	\N	\N	\N	5	DISH
72	G00002	Suất cao cấp	Phần mặn	M00030	Cải thìa xào nấm	\N	12	\N	\N	\N	5	DISH
73	G00002	Suất cao cấp	Phần mặn	M00038	Dưa hấu	\N	12	\N	\N	\N	5	DISH
74	G00001	Suất thường	Phần mặn	\N	\N	35000	12	12	12	\N	6	PORTION
75	G00001	Suất thường	Phần chay	\N	\N	35000	2	2	2	\N	6	PORTION
76	G00001	Suất thường	Phần chay	M00018	Gà chay rim	\N	2	\N	\N	\N	6	DISH
77	G00001	Suất thường	Phần chay	M00020	Cơm gạo lứt	\N	2	\N	\N	\N	6	DISH
78	G00001	Suất thường	Phần chay	M00028	Canh bí đao chay	\N	2	\N	\N	\N	6	DISH
79	G00001	Suất thường	Phần chay	M00036	Giá đỗ xào hẹ	\N	2	\N	\N	\N	6	DISH
80	G00001	Suất thường	Phần mặn	M00011	Thịt heo quay	\N	7	\N	\N	\N	6	DISH
81	G00001	Suất thường	Phần mặn	M00012	Chả cá thì là	\N	5	\N	\N	\N	6	DISH
82	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	12	\N	\N	\N	6	DISH
83	G00001	Suất thường	Phần mặn	M00021	Canh chua cá	\N	12	\N	\N	\N	6	DISH
84	G00001	Suất thường	Phần mặn	M00029	Rau muống xào tỏi	\N	12	\N	\N	\N	6	DISH
85	G00001	Suất thường	Phần mặn	\N	\N	35000	40	40	40	\N	7	PORTION
86	G00001	Suất thường	Phần chay	\N	\N	35000	10	10	10	\N	7	PORTION
87	G00001	Suất thường	Phần chay	M00013	Đậu hũ sốt cà chua	\N	5	\N	\N	\N	7	DISH
88	G00001	Suất thường	Phần chay	M00014	Nấm kho tiêu	\N	5	\N	\N	\N	7	DISH
89	G00001	Suất thường	Phần chay	M00020	Cơm gạo lứt	\N	10	\N	\N	\N	7	DISH
90	G00001	Suất thường	Phần chay	M00026	Canh rau củ chay	\N	10	\N	\N	\N	7	DISH
91	G00001	Suất thường	Phần chay	M00034	Rau củ xào thập cẩm	\N	10	\N	\N	\N	7	DISH
92	G00001	Suất thường	Phần mặn	M00007	Tôm rim thịt	\N	20	\N	\N	\N	7	DISH
93	G00001	Suất thường	Phần mặn	M00008	Bò kho	\N	20	\N	\N	\N	7	DISH
94	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	40	\N	\N	\N	7	DISH
95	G00001	Suất thường	Phần mặn	M00024	Canh khổ qua nhồi thịt	\N	40	\N	\N	\N	7	DISH
96	G00001	Suất thường	Phần mặn	M00032	Su su xào trứng	\N	40	\N	\N	\N	7	DISH
97	G00001	Suất thường	Phần mặn	\N	\N	35000	11	11	11	\N	8	PORTION
98	G00001	Suất thường	Phần chay	\N	\N	35000	4	4	4	\N	8	PORTION
99	G00001	Suất thường	Phần chay	M00013	Đậu hũ sốt cà chua	\N	1	\N	\N	\N	8	DISH
100	G00001	Suất thường	Phần chay	M00014	Nấm kho tiêu	\N	3	\N	\N	\N	8	DISH
101	G00001	Suất thường	Phần chay	M00019	Cơm trắng	\N	4	\N	\N	\N	8	DISH
102	G00001	Suất thường	Phần chay	M00026	Canh rau củ chay	\N	4	\N	\N	\N	8	DISH
103	G00001	Suất thường	Phần chay	M00034	Rau củ xào thập cẩm	\N	4	\N	\N	\N	8	DISH
104	G00001	Suất thường	Phần mặn	M00001	Gà kho gừng	\N	6	\N	\N	\N	8	DISH
105	G00001	Suất thường	Phần mặn	M00002	Cá basa kho tộ	\N	5	\N	\N	\N	8	DISH
106	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	11	\N	\N	\N	8	DISH
107	G00001	Suất thường	Phần mặn	M00022	Canh bí đỏ thịt bằm	\N	11	\N	\N	\N	8	DISH
108	G00001	Suất thường	Phần mặn	M00030	Cải thìa xào nấm	\N	11	\N	\N	\N	8	DISH
109	G00001	Suất thường	Phần mặn	\N	\N	35000	31	31	31	\N	9	PORTION
110	G00001	Suất thường	Phần chay	\N	\N	35000	7	7	7	\N	9	PORTION
111	G00002	Suất cao cấp	Phần mặn	\N	\N	45000	11	11	11	\N	9	PORTION
112	G00001	Suất thường	Phần chay	M00015	Chả chay kho	\N	4	\N	\N	\N	9	DISH
113	G00001	Suất thường	Phần chay	M00016	Đậu hũ non chiên sả	\N	3	\N	\N	\N	9	DISH
114	G00001	Suất thường	Phần chay	M00019	Cơm trắng	\N	7	\N	\N	\N	9	DISH
115	G00001	Suất thường	Phần chay	M00027	Canh nấm chay	\N	7	\N	\N	\N	9	DISH
116	G00001	Suất thường	Phần chay	M00035	Bông cải xào nấm	\N	7	\N	\N	\N	9	DISH
117	G00001	Suất thường	Phần mặn	M00009	Vịt kho gừng	\N	15	\N	\N	\N	9	DISH
118	G00001	Suất thường	Phần mặn	M00010	Cá lóc kho tiêu	\N	16	\N	\N	\N	9	DISH
119	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	31	\N	\N	\N	9	DISH
120	G00001	Suất thường	Phần mặn	M00025	Canh cải thịt bằm	\N	31	\N	\N	\N	9	DISH
121	G00001	Suất thường	Phần mặn	M00033	Đậu que xào thịt bò	\N	31	\N	\N	\N	9	DISH
122	G00002	Suất cao cấp	Phần mặn	M00005	Cá thu sốt cà	\N	11	\N	\N	\N	9	DISH
123	G00002	Suất cao cấp	Phần mặn	M00006	Gà chiên nước mắm	\N	11	\N	\N	\N	9	DISH
124	G00002	Suất cao cấp	Phần mặn	M00019	Cơm trắng	\N	11	\N	\N	\N	9	DISH
125	G00002	Suất cao cấp	Phần mặn	M00024	Canh khổ qua nhồi thịt	\N	11	\N	\N	\N	9	DISH
126	G00002	Suất cao cấp	Phần mặn	M00032	Su su xào trứng	\N	11	\N	\N	\N	9	DISH
127	G00002	Suất cao cấp	Phần mặn	M00040	Chè đậu xanh	\N	11	\N	\N	\N	9	DISH
128	G00001	Suất thường	Phần mặn	\N	\N	35000	12	12	12	\N	10	PORTION
129	G00001	Suất thường	Phần chay	\N	\N	35000	3	3	3	\N	10	PORTION
130	G00001	Suất thường	Phần chay	M00015	Chả chay kho	\N	3	\N	\N	\N	10	DISH
131	G00001	Suất thường	Phần chay	M00020	Cơm gạo lứt	\N	3	\N	\N	\N	10	DISH
132	G00001	Suất thường	Phần chay	M00027	Canh nấm chay	\N	3	\N	\N	\N	10	DISH
133	G00001	Suất thường	Phần chay	M00035	Bông cải xào nấm	\N	3	\N	\N	\N	10	DISH
134	G00001	Suất thường	Phần mặn	M00003	Thịt kho trứng	\N	5	\N	\N	\N	10	DISH
135	G00001	Suất thường	Phần mặn	M00004	Sườn ram mặn	\N	7	\N	\N	\N	10	DISH
136	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	12	\N	\N	\N	10	DISH
137	G00001	Suất thường	Phần mặn	M00023	Canh rau ngót thịt bằm	\N	12	\N	\N	\N	10	DISH
138	G00001	Suất thường	Phần mặn	M00031	Bắp cải xào cà chua	\N	12	\N	\N	\N	10	DISH
139	G00001	Suất thường	Phần mặn	\N	\N	35000	29	29	29	\N	11	PORTION
140	G00001	Suất thường	Phần chay	\N	\N	35000	8	8	8	\N	11	PORTION
141	G00002	Suất cao cấp	Phần mặn	\N	\N	45000	11	11	11	\N	11	PORTION
142	G00001	Suất thường	Phần chay	M00017	Mì căn xào sả ớt	\N	5	\N	\N	\N	11	DISH
143	G00001	Suất thường	Phần chay	M00018	Gà chay rim	\N	3	\N	\N	\N	11	DISH
144	G00001	Suất thường	Phần chay	M00020	Cơm gạo lứt	\N	8	\N	\N	\N	11	DISH
145	G00001	Suất thường	Phần chay	M00028	Canh bí đao chay	\N	8	\N	\N	\N	11	DISH
146	G00001	Suất thường	Phần chay	M00036	Giá đỗ xào hẹ	\N	8	\N	\N	\N	11	DISH
147	G00001	Suất thường	Phần mặn	M00011	Thịt heo quay	\N	14	\N	\N	\N	11	DISH
148	G00001	Suất thường	Phần mặn	M00012	Chả cá thì là	\N	15	\N	\N	\N	11	DISH
149	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	29	\N	\N	\N	11	DISH
150	G00001	Suất thường	Phần mặn	M00021	Canh chua cá	\N	29	\N	\N	\N	11	DISH
151	G00001	Suất thường	Phần mặn	M00029	Rau muống xào tỏi	\N	29	\N	\N	\N	11	DISH
152	G00002	Suất cao cấp	Phần mặn	M00007	Tôm rim thịt	\N	11	\N	\N	\N	11	DISH
153	G00002	Suất cao cấp	Phần mặn	M00008	Bò kho	\N	11	\N	\N	\N	11	DISH
154	G00002	Suất cao cấp	Phần mặn	M00019	Cơm trắng	\N	11	\N	\N	\N	11	DISH
155	G00002	Suất cao cấp	Phần mặn	M00025	Canh cải thịt bằm	\N	11	\N	\N	\N	11	DISH
156	G00002	Suất cao cấp	Phần mặn	M00033	Đậu que xào thịt bò	\N	11	\N	\N	\N	11	DISH
157	G00002	Suất cao cấp	Phần mặn	M00041	Thanh long	\N	11	\N	\N	\N	11	DISH
158	G00001	Suất thường	Phần mặn	\N	\N	35000	11	11	11	\N	12	PORTION
159	G00001	Suất thường	Phần chay	\N	\N	35000	3	3	3	\N	12	PORTION
160	G00001	Suất thường	Phần chay	M00017	Mì căn xào sả ớt	\N	1	\N	\N	\N	12	DISH
161	G00001	Suất thường	Phần chay	M00018	Gà chay rim	\N	2	\N	\N	\N	12	DISH
162	G00001	Suất thường	Phần chay	M00019	Cơm trắng	\N	3	\N	\N	\N	12	DISH
163	G00001	Suất thường	Phần chay	M00028	Canh bí đao chay	\N	3	\N	\N	\N	12	DISH
164	G00001	Suất thường	Phần chay	M00036	Giá đỗ xào hẹ	\N	3	\N	\N	\N	12	DISH
165	G00001	Suất thường	Phần mặn	M00005	Cá thu sốt cà	\N	6	\N	\N	\N	12	DISH
166	G00001	Suất thường	Phần mặn	M00006	Gà chiên nước mắm	\N	5	\N	\N	\N	12	DISH
167	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	11	\N	\N	\N	12	DISH
168	G00001	Suất thường	Phần mặn	M00024	Canh khổ qua nhồi thịt	\N	11	\N	\N	\N	12	DISH
169	G00001	Suất thường	Phần mặn	M00032	Su su xào trứng	\N	11	\N	\N	\N	12	DISH
170	G00001	Suất thường	Phần mặn	\N	\N	35000	39	39	39	\N	13	PORTION
171	G00001	Suất thường	Phần chay	\N	\N	35000	10	10	10	\N	13	PORTION
172	G00001	Suất thường	Phần chay	M00013	Đậu hũ sốt cà chua	\N	4	\N	\N	\N	13	DISH
173	G00001	Suất thường	Phần chay	M00014	Nấm kho tiêu	\N	6	\N	\N	\N	13	DISH
174	G00001	Suất thường	Phần chay	M00019	Cơm trắng	\N	10	\N	\N	\N	13	DISH
175	G00001	Suất thường	Phần chay	M00026	Canh rau củ chay	\N	10	\N	\N	\N	13	DISH
176	G00001	Suất thường	Phần chay	M00034	Rau củ xào thập cẩm	\N	10	\N	\N	\N	13	DISH
177	G00001	Suất thường	Phần mặn	M00001	Gà kho gừng	\N	20	\N	\N	\N	13	DISH
178	G00001	Suất thường	Phần mặn	M00002	Cá basa kho tộ	\N	19	\N	\N	\N	13	DISH
179	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	39	\N	\N	\N	13	DISH
180	G00001	Suất thường	Phần mặn	M00022	Canh bí đỏ thịt bằm	\N	39	\N	\N	\N	13	DISH
181	G00001	Suất thường	Phần mặn	M00030	Cải thìa xào nấm	\N	39	\N	\N	\N	13	DISH
182	G00001	Suất thường	Phần mặn	\N	\N	35000	12	12	12	\N	14	PORTION
183	G00001	Suất thường	Phần chay	\N	\N	35000	2	2	2	\N	14	PORTION
184	G00001	Suất thường	Phần chay	M00014	Nấm kho tiêu	\N	2	\N	\N	\N	14	DISH
185	G00001	Suất thường	Phần chay	M00020	Cơm gạo lứt	\N	2	\N	\N	\N	14	DISH
186	G00001	Suất thường	Phần chay	M00026	Canh rau củ chay	\N	2	\N	\N	\N	14	DISH
187	G00001	Suất thường	Phần chay	M00034	Rau củ xào thập cẩm	\N	2	\N	\N	\N	14	DISH
188	G00001	Suất thường	Phần mặn	M00007	Tôm rim thịt	\N	7	\N	\N	\N	14	DISH
189	G00001	Suất thường	Phần mặn	M00008	Bò kho	\N	5	\N	\N	\N	14	DISH
190	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	12	\N	\N	\N	14	DISH
191	G00001	Suất thường	Phần mặn	M00025	Canh cải thịt bằm	\N	12	\N	\N	\N	14	DISH
192	G00001	Suất thường	Phần mặn	M00033	Đậu que xào thịt bò	\N	12	\N	\N	\N	14	DISH
193	G00001	Suất thường	Phần mặn	\N	\N	35000	31	31	31	\N	15	PORTION
194	G00001	Suất thường	Phần chay	\N	\N	35000	7	7	7	\N	15	PORTION
195	G00002	Suất cao cấp	Phần mặn	\N	\N	45000	12	12	12	\N	15	PORTION
196	G00001	Suất thường	Phần chay	M00015	Chả chay kho	\N	3	\N	\N	\N	15	DISH
197	G00001	Suất thường	Phần chay	M00016	Đậu hũ non chiên sả	\N	4	\N	\N	\N	15	DISH
198	G00001	Suất thường	Phần chay	M00020	Cơm gạo lứt	\N	7	\N	\N	\N	15	DISH
199	G00001	Suất thường	Phần chay	M00027	Canh nấm chay	\N	7	\N	\N	\N	15	DISH
200	G00001	Suất thường	Phần chay	M00035	Bông cải xào nấm	\N	7	\N	\N	\N	15	DISH
201	G00001	Suất thường	Phần mặn	M00003	Thịt kho trứng	\N	16	\N	\N	\N	15	DISH
202	G00001	Suất thường	Phần mặn	M00004	Sườn ram mặn	\N	15	\N	\N	\N	15	DISH
203	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	31	\N	\N	\N	15	DISH
204	G00001	Suất thường	Phần mặn	M00023	Canh rau ngót thịt bằm	\N	31	\N	\N	\N	15	DISH
205	G00001	Suất thường	Phần mặn	M00031	Bắp cải xào cà chua	\N	31	\N	\N	\N	15	DISH
206	G00002	Suất cao cấp	Phần mặn	M00011	Thịt heo quay	\N	12	\N	\N	\N	15	DISH
207	G00002	Suất cao cấp	Phần mặn	M00012	Chả cá thì là	\N	12	\N	\N	\N	15	DISH
208	G00002	Suất cao cấp	Phần mặn	M00019	Cơm trắng	\N	12	\N	\N	\N	15	DISH
209	G00002	Suất cao cấp	Phần mặn	M00022	Canh bí đỏ thịt bằm	\N	12	\N	\N	\N	15	DISH
210	G00002	Suất cao cấp	Phần mặn	M00030	Cải thìa xào nấm	\N	12	\N	\N	\N	15	DISH
211	G00002	Suất cao cấp	Phần mặn	M00038	Dưa hấu	\N	12	\N	\N	\N	15	DISH
212	G00001	Suất thường	Phần mặn	\N	\N	35000	12	12	12	\N	16	PORTION
213	G00001	Suất thường	Phần chay	\N	\N	35000	3	3	3	\N	16	PORTION
214	G00001	Suất thường	Phần chay	M00015	Chả chay kho	\N	2	\N	\N	\N	16	DISH
215	G00001	Suất thường	Phần chay	M00016	Đậu hũ non chiên sả	\N	1	\N	\N	\N	16	DISH
216	G00001	Suất thường	Phần chay	M00019	Cơm trắng	\N	3	\N	\N	\N	16	DISH
217	G00001	Suất thường	Phần chay	M00027	Canh nấm chay	\N	3	\N	\N	\N	16	DISH
218	G00001	Suất thường	Phần chay	M00035	Bông cải xào nấm	\N	3	\N	\N	\N	16	DISH
219	G00001	Suất thường	Phần mặn	M00009	Vịt kho gừng	\N	5	\N	\N	\N	16	DISH
220	G00001	Suất thường	Phần mặn	M00010	Cá lóc kho tiêu	\N	7	\N	\N	\N	16	DISH
221	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	12	\N	\N	\N	16	DISH
222	G00001	Suất thường	Phần mặn	M00021	Canh chua cá	\N	12	\N	\N	\N	16	DISH
223	G00001	Suất thường	Phần mặn	M00029	Rau muống xào tỏi	\N	12	\N	\N	\N	16	DISH
224	G00001	Suất thường	Phần mặn	\N	\N	35000	38	38	38	\N	17	PORTION
225	G00001	Suất thường	Phần chay	\N	\N	35000	11	11	11	\N	17	PORTION
226	G00001	Suất thường	Phần chay	M00017	Mì căn xào sả ớt	\N	6	\N	\N	\N	17	DISH
227	G00001	Suất thường	Phần chay	M00018	Gà chay rim	\N	5	\N	\N	\N	17	DISH
228	G00001	Suất thường	Phần chay	M00019	Cơm trắng	\N	11	\N	\N	\N	17	DISH
229	G00001	Suất thường	Phần chay	M00028	Canh bí đao chay	\N	11	\N	\N	\N	17	DISH
230	G00001	Suất thường	Phần chay	M00036	Giá đỗ xào hẹ	\N	11	\N	\N	\N	17	DISH
231	G00001	Suất thường	Phần mặn	M00005	Cá thu sốt cà	\N	18	\N	\N	\N	17	DISH
232	G00001	Suất thường	Phần mặn	M00006	Gà chiên nước mắm	\N	20	\N	\N	\N	17	DISH
233	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	38	\N	\N	\N	17	DISH
234	G00001	Suất thường	Phần mặn	M00024	Canh khổ qua nhồi thịt	\N	38	\N	\N	\N	17	DISH
235	G00001	Suất thường	Phần mặn	M00032	Su su xào trứng	\N	38	\N	\N	\N	17	DISH
236	G00001	Suất thường	Phần mặn	\N	\N	35000	12	12	12	\N	18	PORTION
237	G00001	Suất thường	Phần chay	\N	\N	35000	3	3	3	\N	18	PORTION
238	G00001	Suất thường	Phần chay	M00017	Mì căn xào sả ớt	\N	3	\N	\N	\N	18	DISH
239	G00001	Suất thường	Phần chay	M00020	Cơm gạo lứt	\N	3	\N	\N	\N	18	DISH
240	G00001	Suất thường	Phần chay	M00028	Canh bí đao chay	\N	3	\N	\N	\N	18	DISH
241	G00001	Suất thường	Phần chay	M00036	Giá đỗ xào hẹ	\N	3	\N	\N	\N	18	DISH
242	G00001	Suất thường	Phần mặn	M00011	Thịt heo quay	\N	5	\N	\N	\N	18	DISH
243	G00001	Suất thường	Phần mặn	M00012	Chả cá thì là	\N	7	\N	\N	\N	18	DISH
244	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	12	\N	\N	\N	18	DISH
245	G00001	Suất thường	Phần mặn	M00022	Canh bí đỏ thịt bằm	\N	12	\N	\N	\N	18	DISH
246	G00001	Suất thường	Phần mặn	M00030	Cải thìa xào nấm	\N	12	\N	\N	\N	18	DISH
247	G00001	Suất thường	Phần mặn	\N	\N	35000	30	30	30	\N	19	PORTION
248	G00001	Suất thường	Phần chay	\N	\N	35000	7	7	7	\N	19	PORTION
249	G00002	Suất cao cấp	Phần mặn	\N	\N	45000	12	12	12	\N	19	PORTION
250	G00001	Suất thường	Phần chay	M00013	Đậu hũ sốt cà chua	\N	4	\N	\N	\N	19	DISH
251	G00001	Suất thường	Phần chay	M00014	Nấm kho tiêu	\N	3	\N	\N	\N	19	DISH
252	G00001	Suất thường	Phần chay	M00020	Cơm gạo lứt	\N	7	\N	\N	\N	19	DISH
253	G00001	Suất thường	Phần chay	M00026	Canh rau củ chay	\N	7	\N	\N	\N	19	DISH
254	G00001	Suất thường	Phần chay	M00034	Rau củ xào thập cẩm	\N	7	\N	\N	\N	19	DISH
255	G00001	Suất thường	Phần mặn	M00007	Tôm rim thịt	\N	15	\N	\N	\N	19	DISH
256	G00001	Suất thường	Phần mặn	M00008	Bò kho	\N	15	\N	\N	\N	19	DISH
257	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	30	\N	\N	\N	19	DISH
258	G00001	Suất thường	Phần mặn	M00025	Canh cải thịt bằm	\N	30	\N	\N	\N	19	DISH
259	G00001	Suất thường	Phần mặn	M00033	Đậu que xào thịt bò	\N	30	\N	\N	\N	19	DISH
260	G00002	Suất cao cấp	Phần mặn	M00003	Thịt kho trứng	\N	12	\N	\N	\N	19	DISH
261	G00002	Suất cao cấp	Phần mặn	M00004	Sườn ram mặn	\N	12	\N	\N	\N	19	DISH
262	G00002	Suất cao cấp	Phần mặn	M00019	Cơm trắng	\N	12	\N	\N	\N	19	DISH
263	G00002	Suất cao cấp	Phần mặn	M00024	Canh khổ qua nhồi thịt	\N	12	\N	\N	\N	19	DISH
264	G00002	Suất cao cấp	Phần mặn	M00032	Su su xào trứng	\N	12	\N	\N	\N	19	DISH
265	G00002	Suất cao cấp	Phần mặn	M00040	Chè đậu xanh	\N	12	\N	\N	\N	19	DISH
266	G00001	Suất thường	Phần mặn	\N	\N	35000	12	12	12	\N	20	PORTION
267	G00001	Suất thường	Phần chay	\N	\N	35000	3	3	3	\N	20	PORTION
268	G00001	Suất thường	Phần chay	M00014	Nấm kho tiêu	\N	3	\N	\N	\N	20	DISH
269	G00001	Suất thường	Phần chay	M00019	Cơm trắng	\N	3	\N	\N	\N	20	DISH
270	G00001	Suất thường	Phần chay	M00026	Canh rau củ chay	\N	3	\N	\N	\N	20	DISH
271	G00001	Suất thường	Phần chay	M00034	Rau củ xào thập cẩm	\N	3	\N	\N	\N	20	DISH
272	G00001	Suất thường	Phần mặn	M00001	Gà kho gừng	\N	7	\N	\N	\N	20	DISH
273	G00001	Suất thường	Phần mặn	M00002	Cá basa kho tộ	\N	5	\N	\N	\N	20	DISH
274	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	12	\N	\N	\N	20	DISH
275	G00001	Suất thường	Phần mặn	M00023	Canh rau ngót thịt bằm	\N	12	\N	\N	\N	20	DISH
276	G00001	Suất thường	Phần mặn	M00031	Bắp cải xào cà chua	\N	12	\N	\N	\N	20	DISH
277	G00001	Suất thường	Phần mặn	\N	\N	35000	31	31	31	\N	21	PORTION
278	G00001	Suất thường	Phần chay	\N	\N	35000	7	7	7	\N	21	PORTION
279	G00002	Suất cao cấp	Phần mặn	\N	\N	45000	11	11	11	\N	21	PORTION
280	G00001	Suất thường	Phần chay	M00015	Chả chay kho	\N	2	\N	\N	\N	21	DISH
281	G00001	Suất thường	Phần chay	M00016	Đậu hũ non chiên sả	\N	5	\N	\N	\N	21	DISH
282	G00001	Suất thường	Phần chay	M00019	Cơm trắng	\N	7	\N	\N	\N	21	DISH
283	G00001	Suất thường	Phần chay	M00027	Canh nấm chay	\N	7	\N	\N	\N	21	DISH
284	G00001	Suất thường	Phần chay	M00035	Bông cải xào nấm	\N	7	\N	\N	\N	21	DISH
285	G00001	Suất thường	Phần mặn	M00009	Vịt kho gừng	\N	16	\N	\N	\N	21	DISH
286	G00001	Suất thường	Phần mặn	M00010	Cá lóc kho tiêu	\N	15	\N	\N	\N	21	DISH
287	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	31	\N	\N	\N	21	DISH
288	G00001	Suất thường	Phần mặn	M00021	Canh chua cá	\N	31	\N	\N	\N	21	DISH
289	G00001	Suất thường	Phần mặn	M00029	Rau muống xào tỏi	\N	31	\N	\N	\N	21	DISH
290	G00002	Suất cao cấp	Phần mặn	M00005	Cá thu sốt cà	\N	11	\N	\N	\N	21	DISH
291	G00002	Suất cao cấp	Phần mặn	M00006	Gà chiên nước mắm	\N	11	\N	\N	\N	21	DISH
292	G00002	Suất cao cấp	Phần mặn	M00019	Cơm trắng	\N	11	\N	\N	\N	21	DISH
293	G00002	Suất cao cấp	Phần mặn	M00025	Canh cải thịt bằm	\N	11	\N	\N	\N	21	DISH
294	G00002	Suất cao cấp	Phần mặn	M00033	Đậu que xào thịt bò	\N	11	\N	\N	\N	21	DISH
295	G00002	Suất cao cấp	Phần mặn	M00041	Thanh long	\N	11	\N	\N	\N	21	DISH
296	G00001	Suất thường	Phần mặn	\N	\N	35000	10	10	10	\N	22	PORTION
297	G00001	Suất thường	Phần chay	\N	\N	35000	4	4	4	\N	22	PORTION
298	G00001	Suất thường	Phần chay	M00015	Chả chay kho	\N	2	\N	\N	\N	22	DISH
299	G00001	Suất thường	Phần chay	M00016	Đậu hũ non chiên sả	\N	2	\N	\N	\N	22	DISH
300	G00001	Suất thường	Phần chay	M00020	Cơm gạo lứt	\N	4	\N	\N	\N	22	DISH
301	G00001	Suất thường	Phần chay	M00027	Canh nấm chay	\N	4	\N	\N	\N	22	DISH
302	G00001	Suất thường	Phần chay	M00035	Bông cải xào nấm	\N	4	\N	\N	\N	22	DISH
303	G00001	Suất thường	Phần mặn	M00003	Thịt kho trứng	\N	5	\N	\N	\N	22	DISH
304	G00001	Suất thường	Phần mặn	M00004	Sườn ram mặn	\N	5	\N	\N	\N	22	DISH
305	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	10	\N	\N	\N	22	DISH
306	G00001	Suất thường	Phần mặn	M00024	Canh khổ qua nhồi thịt	\N	10	\N	\N	\N	22	DISH
307	G00001	Suất thường	Phần mặn	M00032	Su su xào trứng	\N	10	\N	\N	\N	22	DISH
308	G00001	Suất thường	Phần mặn	\N	\N	35000	40	40	40	\N	23	PORTION
309	G00001	Suất thường	Phần chay	\N	\N	35000	9	9	9	\N	23	PORTION
310	G00001	Suất thường	Phần chay	M00017	Mì căn xào sả ớt	\N	5	\N	\N	\N	23	DISH
311	G00001	Suất thường	Phần chay	M00018	Gà chay rim	\N	4	\N	\N	\N	23	DISH
312	G00001	Suất thường	Phần chay	M00020	Cơm gạo lứt	\N	9	\N	\N	\N	23	DISH
313	G00001	Suất thường	Phần chay	M00028	Canh bí đao chay	\N	9	\N	\N	\N	23	DISH
314	G00001	Suất thường	Phần chay	M00036	Giá đỗ xào hẹ	\N	9	\N	\N	\N	23	DISH
315	G00001	Suất thường	Phần mặn	M00011	Thịt heo quay	\N	20	\N	\N	\N	23	DISH
316	G00001	Suất thường	Phần mặn	M00012	Chả cá thì là	\N	20	\N	\N	\N	23	DISH
317	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	40	\N	\N	\N	23	DISH
318	G00001	Suất thường	Phần mặn	M00022	Canh bí đỏ thịt bằm	\N	40	\N	\N	\N	23	DISH
319	G00001	Suất thường	Phần mặn	M00030	Cải thìa xào nấm	\N	40	\N	\N	\N	23	DISH
320	G00001	Suất thường	Phần mặn	\N	\N	35000	12	12	12	\N	24	PORTION
321	G00001	Suất thường	Phần chay	\N	\N	35000	2	2	2	\N	24	PORTION
322	G00001	Suất thường	Phần chay	M00017	Mì căn xào sả ớt	\N	2	\N	\N	\N	24	DISH
323	G00001	Suất thường	Phần chay	M00019	Cơm trắng	\N	2	\N	\N	\N	24	DISH
324	G00001	Suất thường	Phần chay	M00028	Canh bí đao chay	\N	2	\N	\N	\N	24	DISH
325	G00001	Suất thường	Phần chay	M00036	Giá đỗ xào hẹ	\N	2	\N	\N	\N	24	DISH
326	G00001	Suất thường	Phần mặn	M00005	Cá thu sốt cà	\N	5	\N	\N	\N	24	DISH
327	G00001	Suất thường	Phần mặn	M00006	Gà chiên nước mắm	\N	7	\N	\N	\N	24	DISH
328	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	12	\N	\N	\N	24	DISH
329	G00001	Suất thường	Phần mặn	M00025	Canh cải thịt bằm	\N	12	\N	\N	\N	24	DISH
330	G00001	Suất thường	Phần mặn	M00033	Đậu que xào thịt bò	\N	12	\N	\N	\N	24	DISH
331	G00001	Suất thường	Phần mặn	\N	\N	35000	30	30	30	\N	25	PORTION
332	G00001	Suất thường	Phần chay	\N	\N	35000	8	8	8	\N	25	PORTION
333	G00002	Suất cao cấp	Phần mặn	\N	\N	45000	12	12	12	\N	25	PORTION
334	G00001	Suất thường	Phần chay	M00013	Đậu hũ sốt cà chua	\N	5	\N	\N	\N	25	DISH
335	G00001	Suất thường	Phần chay	M00014	Nấm kho tiêu	\N	3	\N	\N	\N	25	DISH
336	G00001	Suất thường	Phần chay	M00019	Cơm trắng	\N	8	\N	\N	\N	25	DISH
337	G00001	Suất thường	Phần chay	M00026	Canh rau củ chay	\N	8	\N	\N	\N	25	DISH
338	G00001	Suất thường	Phần chay	M00034	Rau củ xào thập cẩm	\N	8	\N	\N	\N	25	DISH
339	G00001	Suất thường	Phần mặn	M00001	Gà kho gừng	\N	14	\N	\N	\N	25	DISH
340	G00001	Suất thường	Phần mặn	M00002	Cá basa kho tộ	\N	16	\N	\N	\N	25	DISH
341	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	30	\N	\N	\N	25	DISH
342	G00001	Suất thường	Phần mặn	M00023	Canh rau ngót thịt bằm	\N	30	\N	\N	\N	25	DISH
343	G00001	Suất thường	Phần mặn	M00031	Bắp cải xào cà chua	\N	30	\N	\N	\N	25	DISH
344	G00002	Suất cao cấp	Phần mặn	M00009	Vịt kho gừng	\N	12	\N	\N	\N	25	DISH
345	G00002	Suất cao cấp	Phần mặn	M00010	Cá lóc kho tiêu	\N	12	\N	\N	\N	25	DISH
346	G00002	Suất cao cấp	Phần mặn	M00019	Cơm trắng	\N	12	\N	\N	\N	25	DISH
347	G00002	Suất cao cấp	Phần mặn	M00022	Canh bí đỏ thịt bằm	\N	12	\N	\N	\N	25	DISH
348	G00002	Suất cao cấp	Phần mặn	M00030	Cải thìa xào nấm	\N	12	\N	\N	\N	25	DISH
349	G00002	Suất cao cấp	Phần mặn	M00038	Dưa hấu	\N	12	\N	\N	\N	25	DISH
350	G00001	Suất thường	Phần mặn	\N	\N	35000	11	11	11	\N	26	PORTION
351	G00001	Suất thường	Phần chay	\N	\N	35000	4	4	4	\N	26	PORTION
352	G00001	Suất thường	Phần chay	M00013	Đậu hũ sốt cà chua	\N	2	\N	\N	\N	26	DISH
353	G00001	Suất thường	Phần chay	M00014	Nấm kho tiêu	\N	2	\N	\N	\N	26	DISH
354	G00001	Suất thường	Phần chay	M00020	Cơm gạo lứt	\N	4	\N	\N	\N	26	DISH
355	G00001	Suất thường	Phần chay	M00026	Canh rau củ chay	\N	4	\N	\N	\N	26	DISH
356	G00001	Suất thường	Phần chay	M00034	Rau củ xào thập cẩm	\N	4	\N	\N	\N	26	DISH
357	G00001	Suất thường	Phần mặn	M00007	Tôm rim thịt	\N	6	\N	\N	\N	26	DISH
358	G00001	Suất thường	Phần mặn	M00008	Bò kho	\N	5	\N	\N	\N	26	DISH
359	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	11	\N	\N	\N	26	DISH
360	G00001	Suất thường	Phần mặn	M00021	Canh chua cá	\N	11	\N	\N	\N	26	DISH
361	G00001	Suất thường	Phần mặn	M00029	Rau muống xào tỏi	\N	11	\N	\N	\N	26	DISH
362	G00001	Suất thường	Phần mặn	\N	\N	35000	40	40	40	\N	27	PORTION
363	G00001	Suất thường	Phần chay	\N	\N	35000	9	9	9	\N	27	PORTION
364	G00001	Suất thường	Phần chay	M00015	Chả chay kho	\N	4	\N	\N	\N	27	DISH
365	G00001	Suất thường	Phần chay	M00016	Đậu hũ non chiên sả	\N	5	\N	\N	\N	27	DISH
366	G00001	Suất thường	Phần chay	M00020	Cơm gạo lứt	\N	9	\N	\N	\N	27	DISH
367	G00001	Suất thường	Phần chay	M00027	Canh nấm chay	\N	9	\N	\N	\N	27	DISH
368	G00001	Suất thường	Phần chay	M00035	Bông cải xào nấm	\N	9	\N	\N	\N	27	DISH
369	G00001	Suất thường	Phần mặn	M00003	Thịt kho trứng	\N	21	\N	\N	\N	27	DISH
370	G00001	Suất thường	Phần mặn	M00004	Sườn ram mặn	\N	19	\N	\N	\N	27	DISH
371	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	40	\N	\N	\N	27	DISH
372	G00001	Suất thường	Phần mặn	M00024	Canh khổ qua nhồi thịt	\N	40	\N	\N	\N	27	DISH
373	G00001	Suất thường	Phần mặn	M00032	Su su xào trứng	\N	40	\N	\N	\N	27	DISH
374	G00001	Suất thường	Phần mặn	\N	\N	35000	12	12	12	\N	28	PORTION
375	G00001	Suất thường	Phần chay	\N	\N	35000	3	3	3	\N	28	PORTION
376	G00001	Suất thường	Phần chay	M00016	Đậu hũ non chiên sả	\N	3	\N	\N	\N	28	DISH
377	G00001	Suất thường	Phần chay	M00019	Cơm trắng	\N	3	\N	\N	\N	28	DISH
378	G00001	Suất thường	Phần chay	M00027	Canh nấm chay	\N	3	\N	\N	\N	28	DISH
379	G00001	Suất thường	Phần chay	M00035	Bông cải xào nấm	\N	3	\N	\N	\N	28	DISH
380	G00001	Suất thường	Phần mặn	M00009	Vịt kho gừng	\N	7	\N	\N	\N	28	DISH
381	G00001	Suất thường	Phần mặn	M00010	Cá lóc kho tiêu	\N	5	\N	\N	\N	28	DISH
382	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	12	\N	\N	\N	28	DISH
383	G00001	Suất thường	Phần mặn	M00022	Canh bí đỏ thịt bằm	\N	12	\N	\N	\N	28	DISH
384	G00001	Suất thường	Phần mặn	M00030	Cải thìa xào nấm	\N	12	\N	\N	\N	28	DISH
385	G00001	Suất thường	Phần mặn	\N	\N	35000	29	29	29	\N	29	PORTION
386	G00001	Suất thường	Phần chay	\N	\N	35000	8	8	8	\N	29	PORTION
387	G00002	Suất cao cấp	Phần mặn	\N	\N	45000	11	11	11	\N	29	PORTION
388	G00001	Suất thường	Phần chay	M00017	Mì căn xào sả ớt	\N	3	\N	\N	\N	29	DISH
389	G00001	Suất thường	Phần chay	M00018	Gà chay rim	\N	5	\N	\N	\N	29	DISH
390	G00001	Suất thường	Phần chay	M00019	Cơm trắng	\N	8	\N	\N	\N	29	DISH
391	G00001	Suất thường	Phần chay	M00028	Canh bí đao chay	\N	8	\N	\N	\N	29	DISH
392	G00001	Suất thường	Phần chay	M00036	Giá đỗ xào hẹ	\N	8	\N	\N	\N	29	DISH
393	G00001	Suất thường	Phần mặn	M00005	Cá thu sốt cà	\N	15	\N	\N	\N	29	DISH
394	G00001	Suất thường	Phần mặn	M00006	Gà chiên nước mắm	\N	14	\N	\N	\N	29	DISH
395	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	29	\N	\N	\N	29	DISH
396	G00001	Suất thường	Phần mặn	M00025	Canh cải thịt bằm	\N	29	\N	\N	\N	29	DISH
397	G00001	Suất thường	Phần mặn	M00033	Đậu que xào thịt bò	\N	29	\N	\N	\N	29	DISH
398	G00002	Suất cao cấp	Phần mặn	M00001	Gà kho gừng	\N	11	\N	\N	\N	29	DISH
399	G00002	Suất cao cấp	Phần mặn	M00002	Cá basa kho tộ	\N	11	\N	\N	\N	29	DISH
400	G00002	Suất cao cấp	Phần mặn	M00019	Cơm trắng	\N	11	\N	\N	\N	29	DISH
401	G00002	Suất cao cấp	Phần mặn	M00024	Canh khổ qua nhồi thịt	\N	11	\N	\N	\N	29	DISH
402	G00002	Suất cao cấp	Phần mặn	M00032	Su su xào trứng	\N	11	\N	\N	\N	29	DISH
403	G00002	Suất cao cấp	Phần mặn	M00040	Chè đậu xanh	\N	11	\N	\N	\N	29	DISH
404	G00001	Suất thường	Phần mặn	\N	\N	35000	11	11	11	\N	30	PORTION
405	G00001	Suất thường	Phần chay	\N	\N	35000	3	3	3	\N	30	PORTION
406	G00001	Suất thường	Phần chay	M00017	Mì căn xào sả ớt	\N	2	\N	\N	\N	30	DISH
407	G00001	Suất thường	Phần chay	M00018	Gà chay rim	\N	1	\N	\N	\N	30	DISH
408	G00001	Suất thường	Phần chay	M00020	Cơm gạo lứt	\N	3	\N	\N	\N	30	DISH
409	G00001	Suất thường	Phần chay	M00028	Canh bí đao chay	\N	3	\N	\N	\N	30	DISH
410	G00001	Suất thường	Phần chay	M00036	Giá đỗ xào hẹ	\N	3	\N	\N	\N	30	DISH
411	G00001	Suất thường	Phần mặn	M00011	Thịt heo quay	\N	5	\N	\N	\N	30	DISH
412	G00001	Suất thường	Phần mặn	M00012	Chả cá thì là	\N	6	\N	\N	\N	30	DISH
413	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	11	\N	\N	\N	30	DISH
414	G00001	Suất thường	Phần mặn	M00023	Canh rau ngót thịt bằm	\N	11	\N	\N	\N	30	DISH
415	G00001	Suất thường	Phần mặn	M00031	Bắp cải xào cà chua	\N	11	\N	\N	\N	30	DISH
416	G00001	Suất thường	Phần mặn	\N	\N	35000	30	30	30	\N	31	PORTION
417	G00001	Suất thường	Phần chay	\N	\N	35000	8	8	8	\N	31	PORTION
418	G00002	Suất cao cấp	Phần mặn	\N	\N	45000	11	11	11	\N	31	PORTION
419	G00001	Suất thường	Phần chay	M00013	Đậu hũ sốt cà chua	\N	6	\N	\N	\N	31	DISH
420	G00001	Suất thường	Phần chay	M00014	Nấm kho tiêu	\N	2	\N	\N	\N	31	DISH
421	G00001	Suất thường	Phần chay	M00020	Cơm gạo lứt	\N	8	\N	\N	\N	31	DISH
422	G00001	Suất thường	Phần chay	M00026	Canh rau củ chay	\N	8	\N	\N	\N	31	DISH
423	G00001	Suất thường	Phần chay	M00034	Rau củ xào thập cẩm	\N	8	\N	\N	\N	31	DISH
424	G00001	Suất thường	Phần mặn	M00007	Tôm rim thịt	\N	14	\N	\N	\N	31	DISH
425	G00001	Suất thường	Phần mặn	M00008	Bò kho	\N	16	\N	\N	\N	31	DISH
426	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	30	\N	\N	\N	31	DISH
427	G00001	Suất thường	Phần mặn	M00021	Canh chua cá	\N	30	\N	\N	\N	31	DISH
428	G00001	Suất thường	Phần mặn	M00029	Rau muống xào tỏi	\N	30	\N	\N	\N	31	DISH
429	G00002	Suất cao cấp	Phần mặn	M00003	Thịt kho trứng	\N	11	\N	\N	\N	31	DISH
430	G00002	Suất cao cấp	Phần mặn	M00004	Sườn ram mặn	\N	11	\N	\N	\N	31	DISH
431	G00002	Suất cao cấp	Phần mặn	M00019	Cơm trắng	\N	11	\N	\N	\N	31	DISH
432	G00002	Suất cao cấp	Phần mặn	M00025	Canh cải thịt bằm	\N	11	\N	\N	\N	31	DISH
433	G00002	Suất cao cấp	Phần mặn	M00033	Đậu que xào thịt bò	\N	11	\N	\N	\N	31	DISH
434	G00002	Suất cao cấp	Phần mặn	M00041	Thanh long	\N	11	\N	\N	\N	31	DISH
435	G00001	Suất thường	Phần mặn	\N	\N	35000	11	11	11	\N	32	PORTION
436	G00001	Suất thường	Phần chay	\N	\N	35000	3	3	3	\N	32	PORTION
437	G00001	Suất thường	Phần chay	M00013	Đậu hũ sốt cà chua	\N	2	\N	\N	\N	32	DISH
438	G00001	Suất thường	Phần chay	M00014	Nấm kho tiêu	\N	1	\N	\N	\N	32	DISH
439	G00001	Suất thường	Phần chay	M00019	Cơm trắng	\N	3	\N	\N	\N	32	DISH
440	G00001	Suất thường	Phần chay	M00026	Canh rau củ chay	\N	3	\N	\N	\N	32	DISH
441	G00001	Suất thường	Phần chay	M00034	Rau củ xào thập cẩm	\N	3	\N	\N	\N	32	DISH
442	G00001	Suất thường	Phần mặn	M00001	Gà kho gừng	\N	5	\N	\N	\N	32	DISH
443	G00001	Suất thường	Phần mặn	M00002	Cá basa kho tộ	\N	6	\N	\N	\N	32	DISH
444	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	11	\N	\N	\N	32	DISH
445	G00001	Suất thường	Phần mặn	M00024	Canh khổ qua nhồi thịt	\N	11	\N	\N	\N	32	DISH
446	G00001	Suất thường	Phần mặn	M00032	Su su xào trứng	\N	11	\N	\N	\N	32	DISH
447	G00001	Suất thường	Phần mặn	\N	\N	35000	41	41	41	\N	33	PORTION
448	G00001	Suất thường	Phần chay	\N	\N	35000	9	9	9	\N	33	PORTION
449	G00001	Suất thường	Phần chay	M00015	Chả chay kho	\N	5	\N	\N	\N	33	DISH
450	G00001	Suất thường	Phần chay	M00016	Đậu hũ non chiên sả	\N	4	\N	\N	\N	33	DISH
451	G00001	Suất thường	Phần chay	M00019	Cơm trắng	\N	9	\N	\N	\N	33	DISH
452	G00001	Suất thường	Phần chay	M00027	Canh nấm chay	\N	9	\N	\N	\N	33	DISH
453	G00001	Suất thường	Phần chay	M00035	Bông cải xào nấm	\N	9	\N	\N	\N	33	DISH
454	G00001	Suất thường	Phần mặn	M00009	Vịt kho gừng	\N	20	\N	\N	\N	33	DISH
455	G00001	Suất thường	Phần mặn	M00010	Cá lóc kho tiêu	\N	21	\N	\N	\N	33	DISH
456	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	41	\N	\N	\N	33	DISH
457	G00001	Suất thường	Phần mặn	M00022	Canh bí đỏ thịt bằm	\N	41	\N	\N	\N	33	DISH
458	G00001	Suất thường	Phần mặn	M00030	Cải thìa xào nấm	\N	41	\N	\N	\N	33	DISH
459	G00001	Suất thường	Phần mặn	\N	\N	35000	12	12	12	\N	34	PORTION
460	G00001	Suất thường	Phần chay	\N	\N	35000	2	2	2	\N	34	PORTION
461	G00001	Suất thường	Phần chay	M00016	Đậu hũ non chiên sả	\N	2	\N	\N	\N	34	DISH
462	G00001	Suất thường	Phần chay	M00020	Cơm gạo lứt	\N	2	\N	\N	\N	34	DISH
463	G00001	Suất thường	Phần chay	M00027	Canh nấm chay	\N	2	\N	\N	\N	34	DISH
464	G00001	Suất thường	Phần chay	M00035	Bông cải xào nấm	\N	2	\N	\N	\N	34	DISH
465	G00001	Suất thường	Phần mặn	M00003	Thịt kho trứng	\N	7	\N	\N	\N	34	DISH
466	G00001	Suất thường	Phần mặn	M00004	Sườn ram mặn	\N	5	\N	\N	\N	34	DISH
467	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	12	\N	\N	\N	34	DISH
468	G00001	Suất thường	Phần mặn	M00025	Canh cải thịt bằm	\N	12	\N	\N	\N	34	DISH
469	G00001	Suất thường	Phần mặn	M00033	Đậu que xào thịt bò	\N	12	\N	\N	\N	34	DISH
470	G00001	Suất thường	Phần mặn	\N	\N	35000	30	30	30	\N	35	PORTION
471	G00001	Suất thường	Phần chay	\N	\N	35000	8	8	8	\N	35	PORTION
472	G00002	Suất cao cấp	Phần mặn	\N	\N	45000	12	12	12	\N	35	PORTION
473	G00001	Suất thường	Phần chay	M00017	Mì căn xào sả ớt	\N	3	\N	\N	\N	35	DISH
474	G00001	Suất thường	Phần chay	M00018	Gà chay rim	\N	5	\N	\N	\N	35	DISH
475	G00001	Suất thường	Phần chay	M00020	Cơm gạo lứt	\N	8	\N	\N	\N	35	DISH
476	G00001	Suất thường	Phần chay	M00028	Canh bí đao chay	\N	8	\N	\N	\N	35	DISH
477	G00001	Suất thường	Phần chay	M00036	Giá đỗ xào hẹ	\N	8	\N	\N	\N	35	DISH
478	G00001	Suất thường	Phần mặn	M00011	Thịt heo quay	\N	16	\N	\N	\N	35	DISH
479	G00001	Suất thường	Phần mặn	M00012	Chả cá thì là	\N	14	\N	\N	\N	35	DISH
480	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	30	\N	\N	\N	35	DISH
481	G00001	Suất thường	Phần mặn	M00023	Canh rau ngót thịt bằm	\N	30	\N	\N	\N	35	DISH
482	G00001	Suất thường	Phần mặn	M00031	Bắp cải xào cà chua	\N	30	\N	\N	\N	35	DISH
483	G00002	Suất cao cấp	Phần mặn	M00007	Tôm rim thịt	\N	12	\N	\N	\N	35	DISH
484	G00002	Suất cao cấp	Phần mặn	M00008	Bò kho	\N	12	\N	\N	\N	35	DISH
485	G00002	Suất cao cấp	Phần mặn	M00019	Cơm trắng	\N	12	\N	\N	\N	35	DISH
486	G00002	Suất cao cấp	Phần mặn	M00022	Canh bí đỏ thịt bằm	\N	12	\N	\N	\N	35	DISH
487	G00002	Suất cao cấp	Phần mặn	M00030	Cải thìa xào nấm	\N	12	\N	\N	\N	35	DISH
488	G00002	Suất cao cấp	Phần mặn	M00038	Dưa hấu	\N	12	\N	\N	\N	35	DISH
489	G00001	Suất thường	Phần mặn	\N	\N	35000	12	12	12	\N	36	PORTION
490	G00001	Suất thường	Phần chay	\N	\N	35000	3	3	3	\N	36	PORTION
491	G00001	Suất thường	Phần chay	M00017	Mì căn xào sả ớt	\N	1	\N	\N	\N	36	DISH
492	G00001	Suất thường	Phần chay	M00018	Gà chay rim	\N	2	\N	\N	\N	36	DISH
493	G00001	Suất thường	Phần chay	M00019	Cơm trắng	\N	3	\N	\N	\N	36	DISH
494	G00001	Suất thường	Phần chay	M00028	Canh bí đao chay	\N	3	\N	\N	\N	36	DISH
495	G00001	Suất thường	Phần chay	M00036	Giá đỗ xào hẹ	\N	3	\N	\N	\N	36	DISH
496	G00001	Suất thường	Phần mặn	M00005	Cá thu sốt cà	\N	6	\N	\N	\N	36	DISH
497	G00001	Suất thường	Phần mặn	M00006	Gà chiên nước mắm	\N	6	\N	\N	\N	36	DISH
498	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	12	\N	\N	\N	36	DISH
499	G00001	Suất thường	Phần mặn	M00021	Canh chua cá	\N	12	\N	\N	\N	36	DISH
500	G00001	Suất thường	Phần mặn	M00029	Rau muống xào tỏi	\N	12	\N	\N	\N	36	DISH
501	G00001	Suất thường	Phần mặn	\N	\N	35000	40	40	40	\N	37	PORTION
502	G00001	Suất thường	Phần chay	\N	\N	35000	9	9	9	\N	37	PORTION
503	G00001	Suất thường	Phần chay	M00013	Đậu hũ sốt cà chua	\N	4	\N	\N	\N	37	DISH
504	G00001	Suất thường	Phần chay	M00014	Nấm kho tiêu	\N	5	\N	\N	\N	37	DISH
505	G00001	Suất thường	Phần chay	M00019	Cơm trắng	\N	9	\N	\N	\N	37	DISH
506	G00001	Suất thường	Phần chay	M00026	Canh rau củ chay	\N	9	\N	\N	\N	37	DISH
696	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	160	\N	\N	\N	52	DISH
507	G00001	Suất thường	Phần chay	M00034	Rau củ xào thập cẩm	\N	9	\N	\N	\N	37	DISH
508	G00001	Suất thường	Phần mặn	M00001	Gà kho gừng	\N	20	\N	\N	\N	37	DISH
509	G00001	Suất thường	Phần mặn	M00002	Cá basa kho tộ	\N	20	\N	\N	\N	37	DISH
510	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	40	\N	\N	\N	37	DISH
511	G00001	Suất thường	Phần mặn	M00024	Canh khổ qua nhồi thịt	\N	40	\N	\N	\N	37	DISH
512	G00001	Suất thường	Phần mặn	M00032	Su su xào trứng	\N	40	\N	\N	\N	37	DISH
513	G00001	Suất thường	Phần mặn	\N	\N	35000	12	12	12	\N	38	PORTION
514	G00001	Suất thường	Phần chay	\N	\N	35000	3	3	3	\N	38	PORTION
515	G00001	Suất thường	Phần chay	M00013	Đậu hũ sốt cà chua	\N	3	\N	\N	\N	38	DISH
516	G00001	Suất thường	Phần chay	M00020	Cơm gạo lứt	\N	3	\N	\N	\N	38	DISH
517	G00001	Suất thường	Phần chay	M00026	Canh rau củ chay	\N	3	\N	\N	\N	38	DISH
518	G00001	Suất thường	Phần chay	M00034	Rau củ xào thập cẩm	\N	3	\N	\N	\N	38	DISH
519	G00001	Suất thường	Phần mặn	M00007	Tôm rim thịt	\N	5	\N	\N	\N	38	DISH
520	G00001	Suất thường	Phần mặn	M00008	Bò kho	\N	7	\N	\N	\N	38	DISH
521	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	12	\N	\N	\N	38	DISH
522	G00001	Suất thường	Phần mặn	M00022	Canh bí đỏ thịt bằm	\N	12	\N	\N	\N	38	DISH
523	G00001	Suất thường	Phần mặn	M00030	Cải thìa xào nấm	\N	12	\N	\N	\N	38	DISH
524	G00001	Suất thường	Phần mặn	\N	\N	35000	31	31	\N	\N	39	PORTION
525	G00001	Suất thường	Phần chay	\N	\N	35000	7	7	\N	\N	39	PORTION
526	G00002	Suất cao cấp	Phần mặn	\N	\N	45000	11	11	\N	\N	39	PORTION
527	G00001	Suất thường	Phần chay	M00015	Chả chay kho	\N	5	\N	\N	\N	39	DISH
528	G00001	Suất thường	Phần chay	M00016	Đậu hũ non chiên sả	\N	2	\N	\N	\N	39	DISH
529	G00001	Suất thường	Phần chay	M00020	Cơm gạo lứt	\N	7	\N	\N	\N	39	DISH
530	G00001	Suất thường	Phần chay	M00027	Canh nấm chay	\N	7	\N	\N	\N	39	DISH
531	G00001	Suất thường	Phần chay	M00035	Bông cải xào nấm	\N	7	\N	\N	\N	39	DISH
532	G00001	Suất thường	Phần mặn	M00003	Thịt kho trứng	\N	15	\N	\N	\N	39	DISH
533	G00001	Suất thường	Phần mặn	M00004	Sườn ram mặn	\N	16	\N	\N	\N	39	DISH
534	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	31	\N	\N	\N	39	DISH
535	G00001	Suất thường	Phần mặn	M00025	Canh cải thịt bằm	\N	31	\N	\N	\N	39	DISH
536	G00001	Suất thường	Phần mặn	M00033	Đậu que xào thịt bò	\N	31	\N	\N	\N	39	DISH
537	G00002	Suất cao cấp	Phần mặn	M00011	Thịt heo quay	\N	11	\N	\N	\N	39	DISH
538	G00002	Suất cao cấp	Phần mặn	M00012	Chả cá thì là	\N	11	\N	\N	\N	39	DISH
539	G00002	Suất cao cấp	Phần mặn	M00019	Cơm trắng	\N	11	\N	\N	\N	39	DISH
540	G00002	Suất cao cấp	Phần mặn	M00024	Canh khổ qua nhồi thịt	\N	11	\N	\N	\N	39	DISH
541	G00002	Suất cao cấp	Phần mặn	M00032	Su su xào trứng	\N	11	\N	\N	\N	39	DISH
542	G00002	Suất cao cấp	Phần mặn	M00040	Chè đậu xanh	\N	11	\N	\N	\N	39	DISH
543	G00001	Suất thường	Phần mặn	\N	\N	35000	10	10	\N	\N	40	PORTION
544	G00001	Suất thường	Phần chay	\N	\N	35000	4	4	\N	\N	40	PORTION
545	G00001	Suất thường	Phần chay	M00015	Chả chay kho	\N	2	\N	\N	\N	40	DISH
546	G00001	Suất thường	Phần chay	M00016	Đậu hũ non chiên sả	\N	2	\N	\N	\N	40	DISH
547	G00001	Suất thường	Phần chay	M00019	Cơm trắng	\N	4	\N	\N	\N	40	DISH
548	G00001	Suất thường	Phần chay	M00027	Canh nấm chay	\N	4	\N	\N	\N	40	DISH
549	G00001	Suất thường	Phần chay	M00035	Bông cải xào nấm	\N	4	\N	\N	\N	40	DISH
550	G00001	Suất thường	Phần mặn	M00009	Vịt kho gừng	\N	5	\N	\N	\N	40	DISH
551	G00001	Suất thường	Phần mặn	M00010	Cá lóc kho tiêu	\N	5	\N	\N	\N	40	DISH
552	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	10	\N	\N	\N	40	DISH
553	G00001	Suất thường	Phần mặn	M00023	Canh rau ngót thịt bằm	\N	10	\N	\N	\N	40	DISH
554	G00001	Suất thường	Phần mặn	M00031	Bắp cải xào cà chua	\N	10	\N	\N	\N	40	DISH
555	G00001	Suất thường	Phần mặn	\N	\N	32000	120	120	120	\N	41	PORTION
556	G00001	Suất thường	Phần chay	\N	\N	32000	28	28	28	\N	41	PORTION
557	G00001	Suất thường	Phần chay	M00013	Đậu hũ sốt cà chua	\N	12	\N	\N	\N	41	DISH
558	G00001	Suất thường	Phần chay	M00014	Nấm kho tiêu	\N	16	\N	\N	\N	41	DISH
559	G00001	Suất thường	Phần chay	M00019	Cơm trắng	\N	28	\N	\N	\N	41	DISH
560	G00001	Suất thường	Phần chay	M00026	Canh rau củ chay	\N	28	\N	\N	\N	41	DISH
561	G00001	Suất thường	Phần chay	M00034	Rau củ xào thập cẩm	\N	28	\N	\N	\N	41	DISH
562	G00001	Suất thường	Phần mặn	M00001	Gà kho gừng	\N	60	\N	\N	\N	41	DISH
563	G00001	Suất thường	Phần mặn	M00002	Cá basa kho tộ	\N	60	\N	\N	\N	41	DISH
564	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	120	\N	\N	\N	41	DISH
565	G00001	Suất thường	Phần mặn	M00021	Canh chua cá	\N	120	\N	\N	\N	41	DISH
566	G00001	Suất thường	Phần mặn	M00029	Rau muống xào tỏi	\N	120	\N	\N	\N	41	DISH
567	G00001	Suất thường	Phần mặn	\N	\N	32000	160	160	160	\N	42	PORTION
568	G00001	Suất thường	Phần chay	\N	\N	32000	36	36	36	\N	42	PORTION
569	G00001	Suất thường	Phần chay	M00015	Chả chay kho	\N	20	\N	\N	\N	42	DISH
570	G00001	Suất thường	Phần chay	M00016	Đậu hũ non chiên sả	\N	16	\N	\N	\N	42	DISH
571	G00001	Suất thường	Phần chay	M00020	Cơm gạo lứt	\N	36	\N	\N	\N	42	DISH
572	G00001	Suất thường	Phần chay	M00027	Canh nấm chay	\N	36	\N	\N	\N	42	DISH
573	G00001	Suất thường	Phần chay	M00035	Bông cải xào nấm	\N	36	\N	\N	\N	42	DISH
574	G00001	Suất thường	Phần mặn	M00003	Thịt kho trứng	\N	80	\N	\N	\N	42	DISH
575	G00001	Suất thường	Phần mặn	M00004	Sườn ram mặn	\N	80	\N	\N	\N	42	DISH
576	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	160	\N	\N	\N	42	DISH
577	G00001	Suất thường	Phần mặn	M00022	Canh bí đỏ thịt bằm	\N	160	\N	\N	\N	42	DISH
578	G00001	Suất thường	Phần mặn	M00030	Cải thìa xào nấm	\N	160	\N	\N	\N	42	DISH
579	G00001	Suất thường	Phần mặn	\N	\N	32000	124	124	124	\N	43	PORTION
580	G00001	Suất thường	Phần chay	\N	\N	32000	28	28	28	\N	43	PORTION
581	G00001	Suất thường	Phần chay	M00017	Mì căn xào sả ớt	\N	12	\N	\N	\N	43	DISH
582	G00001	Suất thường	Phần chay	M00018	Gà chay rim	\N	16	\N	\N	\N	43	DISH
583	G00001	Suất thường	Phần chay	M00019	Cơm trắng	\N	28	\N	\N	\N	43	DISH
584	G00001	Suất thường	Phần chay	M00028	Canh bí đao chay	\N	28	\N	\N	\N	43	DISH
585	G00001	Suất thường	Phần chay	M00036	Giá đỗ xào hẹ	\N	28	\N	\N	\N	43	DISH
586	G00001	Suất thường	Phần mặn	M00005	Cá thu sốt cà	\N	64	\N	\N	\N	43	DISH
587	G00001	Suất thường	Phần mặn	M00006	Gà chiên nước mắm	\N	60	\N	\N	\N	43	DISH
588	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	124	\N	\N	\N	43	DISH
589	G00001	Suất thường	Phần mặn	M00023	Canh rau ngót thịt bằm	\N	124	\N	\N	\N	43	DISH
590	G00001	Suất thường	Phần mặn	M00031	Bắp cải xào cà chua	\N	124	\N	\N	\N	43	DISH
591	G00001	Suất thường	Phần mặn	\N	\N	32000	160	160	160	\N	44	PORTION
592	G00001	Suất thường	Phần chay	\N	\N	32000	40	40	40	\N	44	PORTION
593	G00001	Suất thường	Phần chay	M00013	Đậu hũ sốt cà chua	\N	20	\N	\N	\N	44	DISH
594	G00001	Suất thường	Phần chay	M00014	Nấm kho tiêu	\N	20	\N	\N	\N	44	DISH
595	G00001	Suất thường	Phần chay	M00020	Cơm gạo lứt	\N	40	\N	\N	\N	44	DISH
596	G00001	Suất thường	Phần chay	M00026	Canh rau củ chay	\N	40	\N	\N	\N	44	DISH
597	G00001	Suất thường	Phần chay	M00034	Rau củ xào thập cẩm	\N	40	\N	\N	\N	44	DISH
598	G00001	Suất thường	Phần mặn	M00007	Tôm rim thịt	\N	80	\N	\N	\N	44	DISH
599	G00001	Suất thường	Phần mặn	M00008	Bò kho	\N	80	\N	\N	\N	44	DISH
600	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	160	\N	\N	\N	44	DISH
601	G00001	Suất thường	Phần mặn	M00024	Canh khổ qua nhồi thịt	\N	160	\N	\N	\N	44	DISH
602	G00001	Suất thường	Phần mặn	M00032	Su su xào trứng	\N	160	\N	\N	\N	44	DISH
603	G00001	Suất thường	Phần mặn	\N	\N	32000	124	124	124	\N	45	PORTION
604	G00001	Suất thường	Phần chay	\N	\N	32000	28	28	28	\N	45	PORTION
605	G00001	Suất thường	Phần chay	M00015	Chả chay kho	\N	16	\N	\N	\N	45	DISH
606	G00001	Suất thường	Phần chay	M00016	Đậu hũ non chiên sả	\N	12	\N	\N	\N	45	DISH
607	G00001	Suất thường	Phần chay	M00019	Cơm trắng	\N	28	\N	\N	\N	45	DISH
608	G00001	Suất thường	Phần chay	M00027	Canh nấm chay	\N	28	\N	\N	\N	45	DISH
609	G00001	Suất thường	Phần chay	M00035	Bông cải xào nấm	\N	28	\N	\N	\N	45	DISH
610	G00001	Suất thường	Phần mặn	M00009	Vịt kho gừng	\N	60	\N	\N	\N	45	DISH
611	G00001	Suất thường	Phần mặn	M00010	Cá lóc kho tiêu	\N	64	\N	\N	\N	45	DISH
612	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	124	\N	\N	\N	45	DISH
613	G00001	Suất thường	Phần mặn	M00025	Canh cải thịt bằm	\N	124	\N	\N	\N	45	DISH
614	G00001	Suất thường	Phần mặn	M00033	Đậu que xào thịt bò	\N	124	\N	\N	\N	45	DISH
615	G00001	Suất thường	Phần mặn	\N	\N	32000	116	116	116	\N	46	PORTION
616	G00001	Suất thường	Phần chay	\N	\N	32000	32	32	32	\N	46	PORTION
617	G00001	Suất thường	Phần chay	M00017	Mì căn xào sả ớt	\N	20	\N	\N	\N	46	DISH
618	G00001	Suất thường	Phần chay	M00018	Gà chay rim	\N	12	\N	\N	\N	46	DISH
619	G00001	Suất thường	Phần chay	M00020	Cơm gạo lứt	\N	32	\N	\N	\N	46	DISH
620	G00001	Suất thường	Phần chay	M00028	Canh bí đao chay	\N	32	\N	\N	\N	46	DISH
621	G00001	Suất thường	Phần chay	M00036	Giá đỗ xào hẹ	\N	32	\N	\N	\N	46	DISH
622	G00001	Suất thường	Phần mặn	M00011	Thịt heo quay	\N	56	\N	\N	\N	46	DISH
623	G00001	Suất thường	Phần mặn	M00012	Chả cá thì là	\N	60	\N	\N	\N	46	DISH
624	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	116	\N	\N	\N	46	DISH
625	G00001	Suất thường	Phần mặn	M00021	Canh chua cá	\N	116	\N	\N	\N	46	DISH
626	G00001	Suất thường	Phần mặn	M00029	Rau muống xào tỏi	\N	116	\N	\N	\N	46	DISH
627	G00001	Suất thường	Phần mặn	\N	\N	32000	156	156	156	\N	47	PORTION
628	G00001	Suất thường	Phần chay	\N	\N	32000	40	40	40	\N	47	PORTION
629	G00001	Suất thường	Phần chay	M00013	Đậu hũ sốt cà chua	\N	16	\N	\N	\N	47	DISH
630	G00001	Suất thường	Phần chay	M00014	Nấm kho tiêu	\N	24	\N	\N	\N	47	DISH
631	G00001	Suất thường	Phần chay	M00019	Cơm trắng	\N	40	\N	\N	\N	47	DISH
632	G00001	Suất thường	Phần chay	M00026	Canh rau củ chay	\N	40	\N	\N	\N	47	DISH
633	G00001	Suất thường	Phần chay	M00034	Rau củ xào thập cẩm	\N	40	\N	\N	\N	47	DISH
634	G00001	Suất thường	Phần mặn	M00001	Gà kho gừng	\N	80	\N	\N	\N	47	DISH
635	G00001	Suất thường	Phần mặn	M00002	Cá basa kho tộ	\N	76	\N	\N	\N	47	DISH
636	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	156	\N	\N	\N	47	DISH
637	G00001	Suất thường	Phần mặn	M00022	Canh bí đỏ thịt bằm	\N	156	\N	\N	\N	47	DISH
638	G00001	Suất thường	Phần mặn	M00030	Cải thìa xào nấm	\N	156	\N	\N	\N	47	DISH
639	G00001	Suất thường	Phần mặn	\N	\N	32000	124	124	124	\N	48	PORTION
640	G00001	Suất thường	Phần chay	\N	\N	32000	28	28	28	\N	48	PORTION
641	G00001	Suất thường	Phần chay	M00015	Chả chay kho	\N	12	\N	\N	\N	48	DISH
642	G00001	Suất thường	Phần chay	M00016	Đậu hũ non chiên sả	\N	16	\N	\N	\N	48	DISH
643	G00001	Suất thường	Phần chay	M00020	Cơm gạo lứt	\N	28	\N	\N	\N	48	DISH
644	G00001	Suất thường	Phần chay	M00027	Canh nấm chay	\N	28	\N	\N	\N	48	DISH
645	G00001	Suất thường	Phần chay	M00035	Bông cải xào nấm	\N	28	\N	\N	\N	48	DISH
646	G00001	Suất thường	Phần mặn	M00003	Thịt kho trứng	\N	64	\N	\N	\N	48	DISH
647	G00001	Suất thường	Phần mặn	M00004	Sườn ram mặn	\N	60	\N	\N	\N	48	DISH
648	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	124	\N	\N	\N	48	DISH
649	G00001	Suất thường	Phần mặn	M00023	Canh rau ngót thịt bằm	\N	124	\N	\N	\N	48	DISH
650	G00001	Suất thường	Phần mặn	M00031	Bắp cải xào cà chua	\N	124	\N	\N	\N	48	DISH
651	G00001	Suất thường	Phần mặn	\N	\N	32000	152	152	152	\N	49	PORTION
652	G00001	Suất thường	Phần chay	\N	\N	32000	44	44	44	\N	49	PORTION
653	G00001	Suất thường	Phần chay	M00017	Mì căn xào sả ớt	\N	24	\N	\N	\N	49	DISH
654	G00001	Suất thường	Phần chay	M00018	Gà chay rim	\N	20	\N	\N	\N	49	DISH
655	G00001	Suất thường	Phần chay	M00019	Cơm trắng	\N	44	\N	\N	\N	49	DISH
656	G00001	Suất thường	Phần chay	M00028	Canh bí đao chay	\N	44	\N	\N	\N	49	DISH
657	G00001	Suất thường	Phần chay	M00036	Giá đỗ xào hẹ	\N	44	\N	\N	\N	49	DISH
658	G00001	Suất thường	Phần mặn	M00005	Cá thu sốt cà	\N	72	\N	\N	\N	49	DISH
659	G00001	Suất thường	Phần mặn	M00006	Gà chiên nước mắm	\N	80	\N	\N	\N	49	DISH
660	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	152	\N	\N	\N	49	DISH
661	G00001	Suất thường	Phần mặn	M00024	Canh khổ qua nhồi thịt	\N	152	\N	\N	\N	49	DISH
662	G00001	Suất thường	Phần mặn	M00032	Su su xào trứng	\N	152	\N	\N	\N	49	DISH
663	G00001	Suất thường	Phần mặn	\N	\N	32000	120	120	120	\N	50	PORTION
664	G00001	Suất thường	Phần chay	\N	\N	32000	28	28	28	\N	50	PORTION
665	G00001	Suất thường	Phần chay	M00013	Đậu hũ sốt cà chua	\N	16	\N	\N	\N	50	DISH
666	G00001	Suất thường	Phần chay	M00014	Nấm kho tiêu	\N	12	\N	\N	\N	50	DISH
667	G00001	Suất thường	Phần chay	M00020	Cơm gạo lứt	\N	28	\N	\N	\N	50	DISH
668	G00001	Suất thường	Phần chay	M00026	Canh rau củ chay	\N	28	\N	\N	\N	50	DISH
669	G00001	Suất thường	Phần chay	M00034	Rau củ xào thập cẩm	\N	28	\N	\N	\N	50	DISH
670	G00001	Suất thường	Phần mặn	M00007	Tôm rim thịt	\N	60	\N	\N	\N	50	DISH
671	G00001	Suất thường	Phần mặn	M00008	Bò kho	\N	60	\N	\N	\N	50	DISH
672	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	120	\N	\N	\N	50	DISH
673	G00001	Suất thường	Phần mặn	M00025	Canh cải thịt bằm	\N	120	\N	\N	\N	50	DISH
674	G00001	Suất thường	Phần mặn	M00033	Đậu que xào thịt bò	\N	120	\N	\N	\N	50	DISH
675	G00001	Suất thường	Phần mặn	\N	\N	32000	124	124	124	\N	51	PORTION
676	G00001	Suất thường	Phần chay	\N	\N	32000	28	28	28	\N	51	PORTION
677	G00001	Suất thường	Phần chay	M00015	Chả chay kho	\N	8	\N	\N	\N	51	DISH
678	G00001	Suất thường	Phần chay	M00016	Đậu hũ non chiên sả	\N	20	\N	\N	\N	51	DISH
679	G00001	Suất thường	Phần chay	M00019	Cơm trắng	\N	28	\N	\N	\N	51	DISH
680	G00001	Suất thường	Phần chay	M00027	Canh nấm chay	\N	28	\N	\N	\N	51	DISH
681	G00001	Suất thường	Phần chay	M00035	Bông cải xào nấm	\N	28	\N	\N	\N	51	DISH
682	G00001	Suất thường	Phần mặn	M00009	Vịt kho gừng	\N	64	\N	\N	\N	51	DISH
683	G00001	Suất thường	Phần mặn	M00010	Cá lóc kho tiêu	\N	60	\N	\N	\N	51	DISH
684	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	124	\N	\N	\N	51	DISH
685	G00001	Suất thường	Phần mặn	M00021	Canh chua cá	\N	124	\N	\N	\N	51	DISH
686	G00001	Suất thường	Phần mặn	M00029	Rau muống xào tỏi	\N	124	\N	\N	\N	51	DISH
687	G00001	Suất thường	Phần mặn	\N	\N	32000	160	160	160	\N	52	PORTION
688	G00001	Suất thường	Phần chay	\N	\N	32000	36	36	36	\N	52	PORTION
689	G00001	Suất thường	Phần chay	M00017	Mì căn xào sả ớt	\N	20	\N	\N	\N	52	DISH
690	G00001	Suất thường	Phần chay	M00018	Gà chay rim	\N	16	\N	\N	\N	52	DISH
691	G00001	Suất thường	Phần chay	M00020	Cơm gạo lứt	\N	36	\N	\N	\N	52	DISH
692	G00001	Suất thường	Phần chay	M00028	Canh bí đao chay	\N	36	\N	\N	\N	52	DISH
693	G00001	Suất thường	Phần chay	M00036	Giá đỗ xào hẹ	\N	36	\N	\N	\N	52	DISH
694	G00001	Suất thường	Phần mặn	M00011	Thịt heo quay	\N	80	\N	\N	\N	52	DISH
695	G00001	Suất thường	Phần mặn	M00012	Chả cá thì là	\N	80	\N	\N	\N	52	DISH
697	G00001	Suất thường	Phần mặn	M00022	Canh bí đỏ thịt bằm	\N	160	\N	\N	\N	52	DISH
698	G00001	Suất thường	Phần mặn	M00030	Cải thìa xào nấm	\N	160	\N	\N	\N	52	DISH
699	G00001	Suất thường	Phần mặn	\N	\N	32000	120	120	117	3 suất bị đổ canh khi vận chuyển, hai bên thống nhất không tính tiền.	53	PORTION
700	G00001	Suất thường	Phần chay	\N	\N	32000	32	32	32	\N	53	PORTION
701	G00001	Suất thường	Phần chay	M00013	Đậu hũ sốt cà chua	\N	20	\N	\N	\N	53	DISH
702	G00001	Suất thường	Phần chay	M00014	Nấm kho tiêu	\N	12	\N	\N	\N	53	DISH
703	G00001	Suất thường	Phần chay	M00019	Cơm trắng	\N	32	\N	\N	\N	53	DISH
704	G00001	Suất thường	Phần chay	M00026	Canh rau củ chay	\N	32	\N	\N	\N	53	DISH
705	G00001	Suất thường	Phần chay	M00034	Rau củ xào thập cẩm	\N	32	\N	\N	\N	53	DISH
706	G00001	Suất thường	Phần mặn	M00001	Gà kho gừng	\N	56	\N	\N	\N	53	DISH
707	G00001	Suất thường	Phần mặn	M00002	Cá basa kho tộ	\N	64	\N	\N	\N	53	DISH
708	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	120	\N	\N	\N	53	DISH
709	G00001	Suất thường	Phần mặn	M00023	Canh rau ngót thịt bằm	\N	120	\N	\N	\N	53	DISH
710	G00001	Suất thường	Phần mặn	M00031	Bắp cải xào cà chua	\N	120	\N	\N	\N	53	DISH
711	G00001	Suất thường	Phần mặn	\N	\N	32000	160	160	160	\N	54	PORTION
712	G00001	Suất thường	Phần chay	\N	\N	32000	36	36	36	\N	54	PORTION
713	G00001	Suất thường	Phần chay	M00015	Chả chay kho	\N	16	\N	\N	\N	54	DISH
714	G00001	Suất thường	Phần chay	M00016	Đậu hũ non chiên sả	\N	20	\N	\N	\N	54	DISH
715	G00001	Suất thường	Phần chay	M00020	Cơm gạo lứt	\N	36	\N	\N	\N	54	DISH
716	G00001	Suất thường	Phần chay	M00027	Canh nấm chay	\N	36	\N	\N	\N	54	DISH
717	G00001	Suất thường	Phần chay	M00035	Bông cải xào nấm	\N	36	\N	\N	\N	54	DISH
718	G00001	Suất thường	Phần mặn	M00003	Thịt kho trứng	\N	84	\N	\N	\N	54	DISH
719	G00001	Suất thường	Phần mặn	M00004	Sườn ram mặn	\N	76	\N	\N	\N	54	DISH
720	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	160	\N	\N	\N	54	DISH
721	G00001	Suất thường	Phần mặn	M00024	Canh khổ qua nhồi thịt	\N	160	\N	\N	\N	54	DISH
722	G00001	Suất thường	Phần mặn	M00032	Su su xào trứng	\N	160	\N	\N	\N	54	DISH
723	G00001	Suất thường	Phần mặn	\N	\N	32000	116	116	116	\N	55	PORTION
724	G00001	Suất thường	Phần chay	\N	\N	32000	32	32	32	\N	55	PORTION
725	G00001	Suất thường	Phần chay	M00017	Mì căn xào sả ớt	\N	12	\N	\N	\N	55	DISH
726	G00001	Suất thường	Phần chay	M00018	Gà chay rim	\N	20	\N	\N	\N	55	DISH
727	G00001	Suất thường	Phần chay	M00019	Cơm trắng	\N	32	\N	\N	\N	55	DISH
728	G00001	Suất thường	Phần chay	M00028	Canh bí đao chay	\N	32	\N	\N	\N	55	DISH
729	G00001	Suất thường	Phần chay	M00036	Giá đỗ xào hẹ	\N	32	\N	\N	\N	55	DISH
730	G00001	Suất thường	Phần mặn	M00005	Cá thu sốt cà	\N	60	\N	\N	\N	55	DISH
731	G00001	Suất thường	Phần mặn	M00006	Gà chiên nước mắm	\N	56	\N	\N	\N	55	DISH
732	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	116	\N	\N	\N	55	DISH
733	G00001	Suất thường	Phần mặn	M00025	Canh cải thịt bằm	\N	116	\N	\N	\N	55	DISH
734	G00001	Suất thường	Phần mặn	M00033	Đậu que xào thịt bò	\N	116	\N	\N	\N	55	DISH
735	G00001	Suất thường	Phần mặn	\N	\N	32000	120	120	120	\N	56	PORTION
736	G00001	Suất thường	Phần chay	\N	\N	32000	32	32	32	\N	56	PORTION
737	G00001	Suất thường	Phần chay	M00013	Đậu hũ sốt cà chua	\N	24	\N	\N	\N	56	DISH
738	G00001	Suất thường	Phần chay	M00014	Nấm kho tiêu	\N	8	\N	\N	\N	56	DISH
739	G00001	Suất thường	Phần chay	M00020	Cơm gạo lứt	\N	32	\N	\N	\N	56	DISH
740	G00001	Suất thường	Phần chay	M00026	Canh rau củ chay	\N	32	\N	\N	\N	56	DISH
741	G00001	Suất thường	Phần chay	M00034	Rau củ xào thập cẩm	\N	32	\N	\N	\N	56	DISH
742	G00001	Suất thường	Phần mặn	M00007	Tôm rim thịt	\N	56	\N	\N	\N	56	DISH
743	G00001	Suất thường	Phần mặn	M00008	Bò kho	\N	64	\N	\N	\N	56	DISH
744	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	120	\N	\N	\N	56	DISH
745	G00001	Suất thường	Phần mặn	M00021	Canh chua cá	\N	120	\N	\N	\N	56	DISH
746	G00001	Suất thường	Phần mặn	M00029	Rau muống xào tỏi	\N	120	\N	\N	\N	56	DISH
747	G00001	Suất thường	Phần mặn	\N	\N	32000	164	164	164	\N	57	PORTION
748	G00001	Suất thường	Phần chay	\N	\N	32000	36	36	36	\N	57	PORTION
749	G00001	Suất thường	Phần chay	M00015	Chả chay kho	\N	20	\N	\N	\N	57	DISH
750	G00001	Suất thường	Phần chay	M00016	Đậu hũ non chiên sả	\N	16	\N	\N	\N	57	DISH
751	G00001	Suất thường	Phần chay	M00019	Cơm trắng	\N	36	\N	\N	\N	57	DISH
752	G00001	Suất thường	Phần chay	M00027	Canh nấm chay	\N	36	\N	\N	\N	57	DISH
753	G00001	Suất thường	Phần chay	M00035	Bông cải xào nấm	\N	36	\N	\N	\N	57	DISH
754	G00001	Suất thường	Phần mặn	M00009	Vịt kho gừng	\N	80	\N	\N	\N	57	DISH
755	G00001	Suất thường	Phần mặn	M00010	Cá lóc kho tiêu	\N	84	\N	\N	\N	57	DISH
756	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	164	\N	\N	\N	57	DISH
757	G00001	Suất thường	Phần mặn	M00022	Canh bí đỏ thịt bằm	\N	164	\N	\N	\N	57	DISH
758	G00001	Suất thường	Phần mặn	M00030	Cải thìa xào nấm	\N	164	\N	\N	\N	57	DISH
759	G00001	Suất thường	Phần mặn	\N	\N	32000	120	120	120	\N	58	PORTION
760	G00001	Suất thường	Phần chay	\N	\N	32000	32	32	32	\N	58	PORTION
761	G00001	Suất thường	Phần chay	M00017	Mì căn xào sả ớt	\N	12	\N	\N	\N	58	DISH
762	G00001	Suất thường	Phần chay	M00018	Gà chay rim	\N	20	\N	\N	\N	58	DISH
763	G00001	Suất thường	Phần chay	M00020	Cơm gạo lứt	\N	32	\N	\N	\N	58	DISH
764	G00001	Suất thường	Phần chay	M00028	Canh bí đao chay	\N	32	\N	\N	\N	58	DISH
765	G00001	Suất thường	Phần chay	M00036	Giá đỗ xào hẹ	\N	32	\N	\N	\N	58	DISH
766	G00001	Suất thường	Phần mặn	M00011	Thịt heo quay	\N	64	\N	\N	\N	58	DISH
767	G00001	Suất thường	Phần mặn	M00012	Chả cá thì là	\N	56	\N	\N	\N	58	DISH
768	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	120	\N	\N	\N	58	DISH
769	G00001	Suất thường	Phần mặn	M00023	Canh rau ngót thịt bằm	\N	120	\N	\N	\N	58	DISH
770	G00001	Suất thường	Phần mặn	M00031	Bắp cải xào cà chua	\N	120	\N	\N	\N	58	DISH
771	G00001	Suất thường	Phần mặn	\N	\N	32000	160	160	\N	\N	59	PORTION
772	G00001	Suất thường	Phần chay	\N	\N	32000	36	36	\N	\N	59	PORTION
773	G00001	Suất thường	Phần chay	M00013	Đậu hũ sốt cà chua	\N	16	\N	\N	\N	59	DISH
774	G00001	Suất thường	Phần chay	M00014	Nấm kho tiêu	\N	20	\N	\N	\N	59	DISH
775	G00001	Suất thường	Phần chay	M00019	Cơm trắng	\N	36	\N	\N	\N	59	DISH
776	G00001	Suất thường	Phần chay	M00026	Canh rau củ chay	\N	36	\N	\N	\N	59	DISH
777	G00001	Suất thường	Phần chay	M00034	Rau củ xào thập cẩm	\N	36	\N	\N	\N	59	DISH
778	G00001	Suất thường	Phần mặn	M00001	Gà kho gừng	\N	80	\N	\N	\N	59	DISH
779	G00001	Suất thường	Phần mặn	M00002	Cá basa kho tộ	\N	80	\N	\N	\N	59	DISH
780	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	160	\N	\N	\N	59	DISH
781	G00001	Suất thường	Phần mặn	M00024	Canh khổ qua nhồi thịt	\N	160	\N	\N	\N	59	DISH
782	G00001	Suất thường	Phần mặn	M00032	Su su xào trứng	\N	160	\N	\N	\N	59	DISH
783	G00001	Suất thường	Phần mặn	\N	\N	32000	124	\N	\N	\N	60	PORTION
784	G00001	Suất thường	Phần chay	\N	\N	32000	28	\N	\N	\N	60	PORTION
785	G00001	Suất thường	Phần chay	M00015	Chả chay kho	\N	20	\N	\N	\N	60	DISH
786	G00001	Suất thường	Phần chay	M00016	Đậu hũ non chiên sả	\N	8	\N	\N	\N	60	DISH
787	G00001	Suất thường	Phần chay	M00020	Cơm gạo lứt	\N	28	\N	\N	\N	60	DISH
788	G00001	Suất thường	Phần chay	M00027	Canh nấm chay	\N	28	\N	\N	\N	60	DISH
789	G00001	Suất thường	Phần chay	M00035	Bông cải xào nấm	\N	28	\N	\N	\N	60	DISH
790	G00001	Suất thường	Phần mặn	M00003	Thịt kho trứng	\N	60	\N	\N	\N	60	DISH
791	G00001	Suất thường	Phần mặn	M00004	Sườn ram mặn	\N	64	\N	\N	\N	60	DISH
792	G00001	Suất thường	Phần mặn	M00019	Cơm trắng	\N	124	\N	\N	\N	60	DISH
793	G00001	Suất thường	Phần mặn	M00025	Canh cải thịt bằm	\N	124	\N	\N	\N	60	DISH
794	G00001	Suất thường	Phần mặn	M00033	Đậu que xào thịt bò	\N	124	\N	\N	\N	60	DISH
\.


--
-- Data for Name: payment_method; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.payment_method (id, type, account_no, account_holder, status, supplier_id, bank_id, created_at) FROM stdin;
1	BANK_TRANSFER	0071000123456	CONG TY BEP PHUC LOC	ACTIVE	1	1	2026-11-28 10:10:49.188937+07
2	CASH	\N	\N	ACTIVE	1	\N	2026-11-28 10:10:49.188937+07
\.


--
-- Data for Name: payment; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.payment (id, code, requested_amount, amount, paid_date, transaction_ref, status, void_reason, statement_id, payment_method_id, received_method_id, source, created_at, created_by_id, recorded_at, recorded_by_id, voided_at, voided_by_id, version) FROM stdin;
1	PM-2026-00001	11550000	11550000	2026-11-12	FT2611001234	RECORDED	\N	1	1	1	MANUAL	2026-11-11 10:00:00+07	2	2026-11-12 15:00:00+07	3	\N	\N	0
2	PM-2026-00002	11480000	11480000	2026-11-19	FT2611002468	RECORDED	\N	2	1	1	MANUAL	2026-11-18 10:00:00+07	2	2026-11-19 15:00:00+07	3	\N	\N	0
3	PM-2026-00003	11435000	5718000	2026-11-26	FT2611003702	RECORDED	\N	3	1	1	MANUAL	2026-11-25 10:00:00+07	2	2026-11-26 15:00:00+07	3	\N	\N	0
4	PM-2026-00004	27136000	26136000	2026-11-12	FT2611009001	VOIDED	Ghi nhầm số tiền, thực nhận đủ theo sao kê.	4	1	1	MANUAL	2026-11-11 10:00:00+07	325	2026-11-12 15:00:00+07	3	2026-11-12 16:00:00+07	3	0
5	PM-2026-00005	27136000	27136000	2026-11-12	FT2611009001	RECORDED	\N	4	1	1	MANUAL	2026-11-12 16:30:00+07	3	2026-11-12 16:30:00+07	3	\N	\N	0
6	PM-2026-00006	26880000	\N	\N	\N	PENDING	\N	5	1	\N	\N	2026-11-27 14:00:00+07	325	\N	\N	\N	\N	0
\.


--
-- Data for Name: pending_registration; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.pending_registration (id, organization_type, tax_code, form_data, status, created_at, user_account_id) FROM stdin;
1	COMPANY	0900001011	{"wardId": 27478, "address": "12 Tân Thuận Đông", "legalName": "Công ty An Phát (Demo)", "workforceSize": 80, "foodSafetyCert": null, "businessLicense": null, "foodSafetyIssuedOn": null, "foodSafetyExpiresOn": null}	ACTIVATED	2026-11-23 17:03:47.394435+07	2
2	SUPPLIER	0800001011	{"wardId": 27478, "address": "12 Tân Thuận Đông", "legalName": "Công ty Bếp Phúc Lộc (Demo)", "workforceSize": null, "foodSafetyCert": null, "businessLicense": {"key": "registration/6f67b52b-1b19-4de4-9f8e-7c76753ba99d.pdf", "originalName": "demo-only.pdf"}, "foodSafetyIssuedOn": null, "foodSafetyExpiresOn": null}	ACTIVATED	2026-11-23 17:03:48.157773+07	3
\.


--
-- Data for Name: portal_content; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.portal_content (id, content, version, updated_at, updated_by_name) FROM stdin;
1	{"home": {"faq": [{"answer": "Không. Đó là giá tham khảo; giá chính thức theo bảng giá hai bên xác nhận.", "question": "Giá trên hồ sơ nhà cung cấp có phải giá chính thức không?"}, {"answer": "Khi quản trị nền tảng đã xác minh tài khoản và nhà cung cấp đã khai đủ thông tin bắt buộc của hồ sơ.", "question": "Khi nào nhà cung cấp xuất hiện trên trang tìm kiếm?"}, {"answer": "Admin doanh nghiệp tạo tài khoản cho từng nhân viên có email. Nhân viên tự đặt suất trong giờ mở ca; tới giờ đóng ca, số lượng được chốt.", "question": "Nhân viên đặt suất ăn như thế nào?"}, {"answer": "Theo chu kỳ ghi trong hợp đồng. Nhà cung cấp lập bảng kê; doanh nghiệp thanh toán bằng chuyển khoản (có mã VietQR) hoặc tiền mặt theo phương thức nhà cung cấp khai báo, nhà cung cấp xác nhận đã thu. Nền tảng không thu tiền thay hai bên.", "question": "Thanh toán diễn ra thế nào?"}, {"answer": "Một email chỉ có một tài khoản trên toàn nền tảng.", "question": "Một email đăng ký được mấy tài khoản?"}], "steps": [{"text": "Doanh nghiệp lọc nhà cung cấp theo khu vực giao, số suất, ca phục vụ, mức giá rồi gửi lời mời.", "title": "Tìm và mời hợp tác"}, {"text": "Nhà cung cấp gửi bảng giá theo gói suất; bảng giá chỉ có hiệu lực khi doanh nghiệp xác nhận.", "title": "Thống nhất bảng giá"}, {"text": "Nhà cung cấp gửi hợp đồng kèm file PDF; doanh nghiệp xác nhận trên hệ thống.", "title": "Lập hợp đồng"}, {"text": "Nhà cung cấp lập ca ăn và thực đơn tuần cho từng hợp đồng.", "title": "Công bố thực đơn tuần"}, {"text": "Nhân viên đặt suất trong giờ mở ca; tới giờ đóng ca, hệ thống chốt số lượng và lập đơn.", "title": "Nhân viên tự đặt món"}, {"text": "Doanh nghiệp xác nhận số suất nhận được; nhà cung cấp lập bảng kê theo chu kỳ Ngày, Tuần, Tháng hoặc Quý của hợp đồng.", "title": "Giao nhận và thanh toán"}], "company": {"note": null, "points": ["Tìm và so sánh nhà cung cấp đã xác minh", "Xác nhận bảng giá, hợp đồng", "Tạo tài khoản cho từng nhân viên"]}, "employee": {"note": "Tài khoản nhân viên do Admin doanh nghiệp tạo.", "points": ["Xem thực đơn tuần", "Tự đặt suất trong giờ mở ca", "Đổi hoặc hủy lượt đặt trước giờ đóng ca"]}, "heroLead": "Tìm nhà cung cấp đã được xác minh, thống nhất bảng giá và hợp đồng ngay trên hệ thống, để nhân viên tự đặt suất ăn theo thực đơn tuần.", "supplier": {"note": null, "points": ["Hồ sơ công khai sau khi được xác minh", "Nhận lời mời hợp tác", "Quản lý món, gói suất, thực đơn, giao hàng và bảng kê"]}, "heroTitle": "Kết nối doanh nghiệp với nhà cung cấp suất ăn công nghiệp"}, "footer": {"bottomNote": "Đồ án môn Lập trình WWW Java, Nhóm 14.", "description": "Nền tảng kết nối doanh nghiệp với nhà cung cấp suất ăn công nghiệp."}, "forCompanies": {"lead": "Quản lý suất ăn của nhân viên với các nhà cung cấp đang hợp tác, từ bảng giá, hợp đồng tới đơn hàng và thanh toán.", "steps": ["Đăng ký tài khoản công ty và kích hoạt qua link trong email.", "Tìm nhà cung cấp và gửi lời mời hợp tác.", "Xem và xác nhận bảng giá; từ chối thì ghi lý do.", "Xác nhận hợp đồng trên hệ thống, kèm bản scan nếu có.", "Tạo tài khoản cho từng nhân viên; nhân viên tự đặt mật khẩu qua email.", "Xác nhận số suất nhận được khi nhà cung cấp giao hàng.", "Xem bảng kê và thanh toán theo chu kỳ của hợp đồng."], "ctaTitle": "Bắt đầu với tài khoản doanh nghiệp", "highlightText": "Doanh nghiệp có thể hợp tác với nhiều nhà cung cấp cùng lúc; dữ liệu đơn hàng và thanh toán tách theo từng hợp đồng.", "highlightTitle": "Một doanh nghiệp, nhiều nhà cung cấp"}, "forSuppliers": {"lead": "Giới thiệu bếp tới doanh nghiệp, nhận lời mời hợp tác và quản lý thực đơn, giao hàng, bảng kê trên một tài khoản.", "note": "Mỗi nhà cung cấp dùng một tài khoản cho mọi chức năng.", "steps": ["Đăng ký kèm giấy phép kinh doanh và kích hoạt qua email.", "Hoàn thiện hồ sơ: khu vực giao, năng lực phục vụ, ca phục vụ, giấy chứng nhận an toàn thực phẩm, ảnh thực đơn mẫu; gửi xác minh.", "Quản trị nền tảng xác minh; từ lúc đó nhà cung cấp hiện trên trang tìm kiếm.", "Chuẩn bị ngân hàng món, gói suất mẫu và giá tham khảo.", "Nhận lời mời, gửi bảng giá và hợp đồng cho doanh nghiệp.", "Lập ca ăn, thực đơn tuần; giao hàng theo đơn đã chốt.", "Lập bảng kê và ghi nhận thanh toán."], "ctaTitle": "Đưa bếp của bạn lên nền tảng"}}	0	2026-11-28 10:03:45.262489+07	\N
\.


--
-- Data for Name: portion_dish_group; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.portion_dish_group (id, role, selection_quantity, portion_id, dish_category_id) FROM stdin;
1	MAIN	1	1	1
2	SIDE	1	1	6
3	SIDE	1	1	4
4	SIDE	1	1	3
5	MAIN	1	2	2
6	SIDE	1	2	7
7	SIDE	1	2	5
8	SIDE	1	2	3
9	MAIN	2	3	1
10	SIDE	1	3	6
11	SIDE	1	3	4
12	SIDE	1	3	3
13	SIDE	1	3	8
14	MAIN	1	4	1
15	SIDE	1	4	6
16	SIDE	1	4	4
17	SIDE	1	4	3
18	MAIN	1	5	2
19	SIDE	1	5	7
20	SIDE	1	5	5
21	SIDE	1	5	3
22	MAIN	2	6	1
23	SIDE	1	6	6
24	SIDE	1	6	4
25	SIDE	1	6	3
26	SIDE	1	6	8
27	MAIN	1	7	1
28	SIDE	1	7	6
29	SIDE	1	7	4
30	SIDE	1	7	3
195	MAIN	1	48	1
196	SIDE	1	48	6
197	SIDE	1	48	4
198	SIDE	1	48	3
199	MAIN	1	49	2
200	SIDE	1	49	7
201	SIDE	1	49	5
202	SIDE	1	49	3
203	MAIN	1	50	1
204	SIDE	1	50	6
205	SIDE	1	50	4
206	SIDE	1	50	3
207	MAIN	1	51	2
208	SIDE	1	51	7
209	SIDE	1	51	5
210	SIDE	1	51	3
211	MAIN	1	52	1
212	SIDE	1	52	6
213	SIDE	1	52	4
214	SIDE	1	52	3
215	MAIN	1	53	2
216	SIDE	1	53	7
217	SIDE	1	53	5
218	SIDE	1	53	3
219	MAIN	1	54	1
220	SIDE	1	54	6
221	SIDE	1	54	4
222	SIDE	1	54	3
223	MAIN	1	55	2
224	SIDE	1	55	7
225	SIDE	1	55	5
226	SIDE	1	55	3
227	MAIN	2	56	1
228	SIDE	1	56	6
229	SIDE	1	56	4
230	SIDE	1	56	3
231	SIDE	1	56	8
232	MAIN	1	57	1
233	SIDE	1	57	6
234	SIDE	1	57	4
235	SIDE	1	57	3
236	MAIN	1	58	2
237	SIDE	1	58	7
238	SIDE	1	58	5
239	SIDE	1	58	3
240	MAIN	1	59	1
241	SIDE	1	59	6
242	SIDE	1	59	4
243	SIDE	1	59	3
244	MAIN	1	60	2
245	SIDE	1	60	7
246	SIDE	1	60	5
247	SIDE	1	60	3
248	MAIN	1	61	1
249	SIDE	1	61	6
250	SIDE	1	61	4
251	SIDE	1	61	3
252	MAIN	1	62	2
253	SIDE	1	62	7
254	SIDE	1	62	5
255	SIDE	1	62	3
256	MAIN	1	63	1
257	SIDE	1	63	6
258	SIDE	1	63	4
259	SIDE	1	63	3
260	MAIN	1	64	2
261	SIDE	1	64	7
262	SIDE	1	64	5
263	SIDE	1	64	3
264	MAIN	2	65	1
265	SIDE	1	65	6
266	SIDE	1	65	4
267	SIDE	1	65	3
268	SIDE	1	65	8
269	MAIN	1	66	1
270	SIDE	1	66	6
271	SIDE	1	66	4
272	SIDE	1	66	3
273	MAIN	1	67	2
274	SIDE	1	67	7
275	SIDE	1	67	5
276	SIDE	1	67	3
\.


--
-- Data for Name: portion_item; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.portion_item (portion_dish_group_id, dish_structure_item_id) FROM stdin;
1	1
1	2
2	9
3	7
4	5
5	3
5	4
6	10
7	8
8	6
9	1
9	2
10	9
11	7
12	5
13	11
14	1
14	2
15	9
16	7
17	5
18	3
18	4
19	10
20	8
21	6
22	1
22	2
23	9
24	7
25	5
26	11
27	1
27	2
28	9
29	7
30	5
195	1
195	2
196	9
197	7
198	5
199	3
199	4
200	10
201	8
202	6
203	1
203	2
204	9
205	7
206	5
207	3
207	4
208	10
209	8
210	6
211	1
211	2
212	9
213	7
214	5
215	3
215	4
216	10
217	8
218	6
219	1
219	2
220	9
221	7
222	5
223	3
223	4
224	10
225	8
226	6
227	1
227	2
228	9
229	7
230	5
231	11
232	1
232	2
233	9
234	7
235	5
236	3
236	4
237	10
238	8
239	6
240	1
240	2
241	9
242	7
243	5
244	3
244	4
245	10
246	8
247	6
248	1
248	2
249	9
250	7
251	5
252	3
252	4
253	10
254	8
255	6
256	1
256	2
257	9
258	7
259	5
260	3
260	4
261	10
262	8
263	6
264	1
264	2
265	9
266	7
267	5
268	11
269	1
269	2
270	9
271	7
272	5
273	3
273	4
274	10
275	8
276	6
\.


--
-- Data for Name: refresh_token; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.refresh_token (id, token_hash, expires_at, last_used_at, revoked_at, user_account_id, replaced_by_id) FROM stdin;
\.


--
-- Data for Name: supplier_code_counter; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.supplier_code_counter (supplier_id, prefix, last_no) FROM stdin;
1	M	41
1	G	2
2	G	2
3	G	2
4	G	2
5	G	2
6	G	2
7	G	2
8	G	2
9	G	2
10	G	2
11	G	2
12	G	2
13	G	2
14	G	2
\.


--
-- Data for Name: supplier_meal_type; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.supplier_meal_type (supplier_id, meal_type_id) FROM stdin;
1	3
1	1
1	2
1	6
2	2
2	6
3	2
3	3
4	2
4	1
5	2
5	3
6	2
6	6
7	2
7	3
7	1
8	2
9	2
9	3
10	2
10	1
10	6
11	2
11	3
12	2
13	2
13	3
13	1
14	2
14	3
14	1
\.


--
-- Data for Name: supplier_menu_photo; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.supplier_menu_photo (id, supplier_id, file_key, file_name, sort_order, created_at) FROM stdin;
\.


--
-- Data for Name: supplier_ward; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.supplier_ward (supplier_id, ward_id) FROM stdin;
1	27478
1	26740
1	27265
1	27286
1	27475
2	27265
2	27097
2	26782
2	27478
3	26824
3	27013
3	25760
3	27265
3	27097
4	27349
4	25942
4	26929
5	26803
5	26740
5	27475
5	27349
6	27478
6	27286
6	27139
6	26803
6	26740
7	27265
7	27097
7	26782
8	26824
8	27013
8	25760
8	27265
9	27349
9	25942
9	26929
9	26824
9	27013
10	26803
10	26740
10	27475
11	27478
11	27286
11	27139
11	26803
12	27265
12	27097
12	26782
12	27478
12	27286
13	26824
13	27013
13	25760
14	26824
14	27013
14	25760
\.


--
-- Data for Name: template_price_item; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.template_price_item (id, sample_price, supplier_id, meal_package_id) FROM stdin;
1	35000	1	1
2	45000	1	2
3	32000	2	6
4	44000	2	7
5	30000	3	8
6	42000	3	9
7	35000	4	10
8	47000	4	11
9	33000	5	12
10	45000	5	13
11	28000	6	14
12	40000	6	15
13	27000	7	16
14	39000	7	17
15	30000	8	18
16	42000	8	19
17	36000	9	20
18	48000	9	21
19	34000	10	22
20	46000	10	23
21	38000	11	24
22	50000	11	25
23	31000	12	26
24	43000	12	27
25	29000	13	28
26	41000	13	29
27	29000	14	63
28	41000	14	64
\.


--
-- Data for Name: verification_submission; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.verification_submission (id, submitted_at, status, reason, reviewed_at, supplier_id, user_account_id, business_license_file_key, business_license_file_name, version) FROM stdin;
1	2026-11-23 17:03:48.366993+07	VERIFIED	\N	2026-11-23 17:03:48.496975+07	1	1	registration/6f67b52b-1b19-4de4-9f8e-7c76753ba99d.pdf	demo-only.pdf	1
2	2026-11-04 09:00:00+07	VERIFIED	\N	2026-11-06 10:00:00+07	2	129	registration/demo-license-1.pdf	giay-phep-kinh-doanh.pdf	0
3	2026-11-05 09:00:00+07	VERIFIED	\N	2026-11-07 10:00:00+07	3	130	registration/demo-license-2.pdf	giay-phep-kinh-doanh.pdf	0
4	2026-11-06 09:00:00+07	VERIFIED	\N	2026-11-08 10:00:00+07	4	131	registration/demo-license-3.pdf	giay-phep-kinh-doanh.pdf	0
5	2026-11-07 09:00:00+07	VERIFIED	\N	2026-11-09 10:00:00+07	5	132	registration/demo-license-4.pdf	giay-phep-kinh-doanh.pdf	0
6	2026-11-08 09:00:00+07	VERIFIED	\N	2026-11-10 10:00:00+07	6	133	registration/demo-license-5.pdf	giay-phep-kinh-doanh.pdf	0
7	2026-11-09 09:00:00+07	VERIFIED	\N	2026-11-11 10:00:00+07	7	134	registration/demo-license-6.pdf	giay-phep-kinh-doanh.pdf	0
8	2026-11-10 09:00:00+07	VERIFIED	\N	2026-11-12 10:00:00+07	8	135	registration/demo-license-7.pdf	giay-phep-kinh-doanh.pdf	0
9	2026-11-11 09:00:00+07	VERIFIED	\N	2026-11-13 10:00:00+07	9	136	registration/demo-license-8.pdf	giay-phep-kinh-doanh.pdf	0
10	2026-11-12 09:00:00+07	VERIFIED	\N	2026-11-14 10:00:00+07	10	137	registration/demo-license-9.pdf	giay-phep-kinh-doanh.pdf	0
11	2026-11-13 09:00:00+07	VERIFIED	\N	2026-11-15 10:00:00+07	11	138	registration/demo-license-10.pdf	giay-phep-kinh-doanh.pdf	0
12	2026-11-14 09:00:00+07	SUBMITTED	\N	\N	12	139	registration/demo-license-11.pdf	giay-phep-kinh-doanh.pdf	0
13	2026-11-15 09:00:00+07	NEEDS_INFO	Bản scan giấy phép kinh doanh bị mờ, đề nghị tải lại bản rõ nét.	2026-11-18 10:00:00+07	13	1	registration/demo-license-12.pdf	giay-phep-kinh-doanh.pdf	0
14	2026-11-25 09:00:00+07	RESUBMITTED	\N	\N	13	140	registration/demo-license-12.pdf	giay-phep-kinh-doanh.pdf	0
15	2026-11-24 09:00:00+07	NEEDS_INFO	Giấy chứng nhận an toàn thực phẩm chưa có trong hồ sơ, đề nghị bổ sung.	2026-11-26 10:00:00+07	14	1	registration/demo-license-12.pdf	giay-phep-kinh-doanh.pdf	0
\.


--
-- Name: account_token_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.account_token_id_seq', 2, true);


--
-- Name: address_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.address_id_seq', 67, true);


--
-- Name: bank_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.bank_id_seq', 31, true);


--
-- Name: company_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.company_id_seq', 36, true);


--
-- Name: company_lock_log_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.company_lock_log_id_seq', 1, true);


--
-- Name: contract_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.contract_id_seq', 19, true);


--
-- Name: contract_scope_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.contract_scope_id_seq', 20, true);


--
-- Name: contract_template_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.contract_template_id_seq', 1, true);


--
-- Name: contract_termination_request_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.contract_termination_request_id_seq', 10, true);


--
-- Name: default_dish_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.default_dish_id_seq', 8, true);


--
-- Name: delivery_address_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.delivery_address_id_seq', 19, true);


--
-- Name: department_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.department_id_seq', 101, true);


--
-- Name: dish_category_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.dish_category_id_seq', 60, true);


--
-- Name: dish_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.dish_id_seq', 41, true);


--
-- Name: dish_structure_item_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.dish_structure_item_id_seq', 11, true);


--
-- Name: employee_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.employee_id_seq', 356, true);


--
-- Name: invitation_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.invitation_id_seq', 28, true);


--
-- Name: kitchen_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.kitchen_id_seq', 14, true);


--
-- Name: meal_order_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.meal_order_id_seq', 60, true);


--
-- Name: meal_package_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.meal_package_id_seq', 64, true);


--
-- Name: meal_registration_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.meal_registration_id_seq', 1274, true);


--
-- Name: meal_shift_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.meal_shift_id_seq', 4, true);


--
-- Name: meal_type_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.meal_type_id_seq', 7, true);


--
-- Name: menu_cell_history_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.menu_cell_history_id_seq', 1, false);


--
-- Name: menu_cell_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.menu_cell_id_seq', 968, true);


--
-- Name: notification_outbox_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.notification_outbox_id_seq', 13, true);


--
-- Name: order_line_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.order_line_id_seq', 794, true);


--
-- Name: partnership_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.partnership_id_seq', 21, true);


--
-- Name: payment_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.payment_id_seq', 6, true);


--
-- Name: payment_method_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.payment_method_id_seq', 2, true);


--
-- Name: pending_registration_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.pending_registration_id_seq', 2, true);


--
-- Name: portion_dish_group_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.portion_dish_group_id_seq', 276, true);


--
-- Name: portion_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.portion_id_seq', 67, true);


--
-- Name: price_list_package_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.price_list_package_id_seq', 36, true);


--
-- Name: price_list_version_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.price_list_version_id_seq', 29, true);


--
-- Name: province_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.province_id_seq', 35, false);


--
-- Name: refresh_token_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.refresh_token_id_seq', 203, true);


--
-- Name: serving_menu_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.serving_menu_id_seq', 5, true);


--
-- Name: shift_day_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.shift_day_id_seq', 86, true);


--
-- Name: statement_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.statement_id_seq', 6, true);


--
-- Name: supplier_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.supplier_id_seq', 14, true);


--
-- Name: supplier_menu_photo_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.supplier_menu_photo_id_seq', 1, false);


--
-- Name: template_price_item_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.template_price_item_id_seq', 28, true);


--
-- Name: user_account_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.user_account_id_seq', 371, true);


--
-- Name: verification_submission_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.verification_submission_id_seq', 15, true);


--
-- Name: ward_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.ward_id_seq', 32248, true);


--
-- Name: weekly_menu_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.weekly_menu_id_seq', 12, true);


--
-- PostgreSQL database dump complete
--

