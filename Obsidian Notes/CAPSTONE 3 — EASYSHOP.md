
# CAPSTONE 3 — EASYSHOP

---

## Development Notes and Implementation Roadmap

**Developer:** Shiwlaraz Das  
**Program:** Year Up United – Application Development  
**Project:** EasyShop E-Commerce Application  
**Started:** December 23, 2026  
**Last updated:** December 24, 2026

**Step 2**: **Project setup and Fronted**
step 1.1 -- Extract starter files for project to run on intelij
step 1.2 -- Front-End Project Contains --
			1. HTML
			2. CSS
			3. JAVASCRIPT
			4. BOOTSTRAP
			5. AXIOS
			6. MUSTACHE TEMPLATES

Step 1.3 -- BackEnd Application Contains
			1. JAVA 
			2. SPRING BOOT
			3. SPRING SECURITY
			4. REST API 
			5. JWT Authentication
			6. JDBCJAv
			7. Maven.
Step 1.4 -- Database and others
				1. Database : MySQL
				2. Testing : Insomnia
Structure --
		FrontEnd - RestApi - Data Access - MySQL
Step 1.4.1 -- Running The front End 
			1:  Navigating to the "capstone-client-easyshop"
			2: Starting the Python Server Using 
				python -m http.server 5500 --bind 127.0.0.1
			3: curl http://127.0.0.1:5500/index.html to verify the front website
				is running properly.
		

---
**Step 2 — MySQL Database Setup**
	step 2.1 -- Connecting The database
			1. Host: Localhost 
			2. Port 3306
			3. Username : Root
			4. Passwd : ${DBPASSWD}
	step 2.2 -- Creating the database Using the database Script
			1: From SQL workbench open file,
			2: Locate database file,
			3: Run and create the database
			4: USE easyshop; SHOW TABLES; to verify the data tables. 
			

---
**Step 3 — Spring Boot Backend Setup**
	Step 3.1 -- Start the backend project
	Step 3.2 -- Configure the database Connection using ENV 
			1.  Database properties (Change)
				1. ${DB_PASSWORD}
			2. Run -> Edit Configuration -> ECommerceApplication -> Environmental variable
			3. (Add) ->       1. DB_NAME=easyshop
						2. DB_USERNAME=root
						3. DB_PASSWORD=SQLPASSWORD
	step 3.3 -- Verify the appilcation
			1: After starting the application check Logs
				1. Tomcat started on port 8080
				2. Started ECommerceApplication
			2: Access The Swagger UI, http://localhost:8080/swagger-ui.html to
				verify the HTTP responses
	step 3.4 -- Secure JWT Secrets
			1: Check the application properties for jwt.secret and jwt.token-timeout
			2: Create a secret in the Powershell if its exposed, 
			3: add it as ENV in RUN -> Edit Configuration -> Modify Option ->
				-> environmental variable 
				1: add : JWT_SECRET=Newly created secret 
				2: Run the application and verifying using Post Login
					{"username": "admin",
					"password": "password"}
				3: it should return Token with the response
	Step 3.5 -- Verify the frontend and backend 
		1. Verify the backend	
			1: Check http://localhost:8080/products
			2: use the pretty print for JSON responses
		2. verify the frontend
			1: Check http://127.0.0.1:5500
		Step 3.5.1 --
		 Now its working all together and the worksteps are:
				1: MySQL is running with the Easyshop data
				2: Intelij starts the Spring boot
				3: Python server opens the frontend files using localhost
				4: Browser Loads the page
				5: Page asks Spring boot for products
				6: Spring boot asks mySQL to get the products and displays them. 
		Step 3.5.2 -- (V.V.I) Inspect JWT Token Using Browser Developer Tools
				1. Open Developer tool using F12,
				2. Select Application from the (+) button 
				3. Form application to Storage and Local-storage
				4. From local Storage to http://127.0.0.1:5500
				5. Inspect the generated token
			

---
**Step 4 — **Project Planning and Design****
	Step 4.1 - Diagramming and Architecture
		s