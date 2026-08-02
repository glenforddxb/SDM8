-- Default settings & initial metadata (The 74 standard deliverables extracted from the SDLC requirements images)

-- Default system settings
INSERT INTO sdm_settings (config_key, config_value) VALUES ('app_name', 'Software Development Document Environment');
INSERT INTO sdm_settings (config_key, config_value) VALUES ('ldap_enabled', 'false');
INSERT INTO sdm_settings (config_key, config_value) VALUES ('mfa_enabled', 'false');
INSERT INTO sdm_settings (config_key, config_value) VALUES ('notifications_enabled', 'false');
INSERT INTO sdm_settings (config_key, config_value) VALUES ('polling_folder_path', './polls');
INSERT INTO sdm_settings (config_key, config_value) VALUES ('max_failed_attempts', '3');
INSERT INTO sdm_settings (config_key, config_value) VALUES ('password_expiration_days', '90');

-- Default mock user accounts (Passwords are pre-hashed for 'password' in BCrypt)
-- Maker user
INSERT INTO sdm_users (username, password, full_name, role, failed_attempts, account_locked)
VALUES ('maker', '$2a$10$lpxMH6quoVfk/CzBnUVjm.9mk6N.YFuR4eENH5NXUWJDPt1MPtRy.', 'System Maker User', 'MAKER', 0, false);

-- Checker user
INSERT INTO sdm_users (username, password, full_name, role, failed_attempts, account_locked)
VALUES ('checker', '$2a$10$lpxMH6quoVfk/CzBnUVjm.9mk6N.YFuR4eENH5NXUWJDPt1MPtRy.', 'System Checker User', 'CHECKER', 0, false);

-- Admin user
INSERT INTO sdm_users (username, password, full_name, role, failed_attempts, account_locked)
VALUES ('admin', '$2a$10$lpxMH6quoVfk/CzBnUVjm.9mk6N.YFuR4eENH5NXUWJDPt1MPtRy.', 'System Administrator', 'ADMIN', 0, false);


-- 74 SDLC Deliverables mapped in exact sequential order
-- Phase 1: Prioritisation (P001 - P004)
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Prioritisation', 'P001', 'Project Deliverables Checklist', 'Defines the mandatory and optional deliverables required for the project based on tier and scope.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Prioritisation', 'P002', 'Capabilities Workshop Deck', 'Presentation and planning material for identifying strategic and operational business capabilities.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Prioritisation', 'P003', 'Investment Proposal', 'Formal request for funding, outlining benefits, costs, risks, and strategic alignment.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Prioritisation', 'P004', 'High Level Solution', 'Preliminary architectural concept, outlining system interactions and key technology choices.');

-- Phase 2: Pre-project (P005 - P021)
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Pre-project', 'P005', 'Business Requirement Document (BRD)', 'Captures the business goals, user requirements, and detailed functional needs.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Pre-project', 'P006', 'Privacy by Design Assessment Workbook', 'Evaluates privacy impact and embeds privacy controls into the design upfront.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Pre-project', 'P007', 'Data Protection Impact Assessment (DPIA) Questionnaire', 'A questionnaire assessing risk to personal data processing.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Pre-project', 'P008', 'User Journey and Business Capabilities Matrix', 'Maps user interaction journeys against required capability modules.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Pre-project', 'P009', 'Capability Scope Document', 'Defines the capabilities in and out of scope for the current project phase.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Pre-project', 'P010', 'Information Security Risk Assessment (ISRA) Report', 'Initial assessment of potential security threats, vulnerabilities, and mitigations.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Pre-project', 'P011', 'Infrastructure BOM', 'Bill of Materials specifying hardware, software licenses, and cloud resources needed.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Pre-project', 'P012', 'Change Assessment Checklist', 'Evaluates organizational change management impact and training needs.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Pre-project', 'P013', 'Application Security and Quality Dev Oversight Compliance', 'Checks adherence to quality gates and secure coding guidelines during early phases.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Pre-project', 'P014', 'Access Management Policy', 'Specifies identities, roles, and access controls to be implemented.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Pre-project', 'P015', 'Project Resource Plan', 'Details resource allocation, timelines, roles, and budget requirements.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Pre-project', 'P016', 'Business Case', 'Comprehensive analysis supporting the project investment, ROI, and risk analysis.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Pre-project', 'P017', 'Quality Readiness Assessment (QRA)', 'Assesses criteria readiness for transitioning into full-scale project design and development.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Pre-project', 'P018', 'FSC Document', 'Financial Services Compliance review and clearance sheet.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Pre-project', 'P019', 'Application Security Assessment (AST) Reports (DAST)', 'Dynamic Application Security Testing report for scanning live application runtimes.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Pre-project', 'P020', 'Application Security Assessment (AST) Reports (ACS Container Scanning)', 'Scans container images for vulnerabilities and policy compliance.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Pre-project', 'P021', 'Application Security Testing Tracker', 'Master tracker monitoring status and fixes of all identified vulnerabilities.');

-- Phase 3: Analysis (P022 - P029)
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Analysis', 'P022', 'Test Strategy', 'Defines test levels, scope, resources, schedules, and defect-logging procedures.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Analysis', 'P023', 'Functional Specification', 'Detailed specifications of functions, UI wireframes, validation rules, and business logic.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Analysis', 'P024', 'Data Conversion Spec', 'Details target-to-source data mapping, migration rules, and reconciliation logic.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Analysis', 'P025', 'OAT / Operational Architecture Matrix', 'Maps infrastructure resilience, backup, and high-availability operational requirements.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Analysis', 'P026', 'PDC Meeting Deck', 'Project Decision Committee review material and milestone slides.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Analysis', 'P027', 'BID SOM Form', 'Business Identification and Solution Option Matrix form.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Analysis', 'P028', 'Traceability Report', 'Ensures that all requirements in the BRD are traced to functional specifications.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Analysis', 'P029', 'Design Specs: System', 'High-level design document detailing system-level integrations and design patterns.');

-- Phase 4: Design (P030 - P036)
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Design', 'P030', 'Test Cases and Execution Report', 'Written test scenarios, test cases, and their execution statuses.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Design', 'P031', 'PRQ Checklist (Production Readiness Assessment)', 'Assesses readiness criteria for transitioning systems to production environments.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Design', 'P032', 'DPIA Assessment Workbook', 'Self-assessment checklist and deep-dive report on data privacy compliance.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Design', 'P033', 'Information Security Review Assessment (ISRA) Report', 'Comprehensive security sign-off based on threat modeling and risk levels.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Design', 'P034', 'Application Security Assessment (AST) Reports for Design (SAST & SCA)', 'Static application scanning and software composition analysis of libraries.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Design', 'P035', 'Unit Test Execution Report', 'Results of developer unit tests and code coverage percentages.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Design', 'P036', 'Source Code Review Report', 'Peer code review approvals and verification logs.');

-- Phase 5: Build (P037 - P040)
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Build', 'P037', 'Code Quality Scanning Report', 'SonarQube or equivalent static scan report demonstrating compliance with quality gates.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Build', 'P038', 'Ops Commission Work Plan', 'Operational runbook for server setup, commissioning, and validation.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Build', 'P039', 'Test and Defect Status Report', 'Summary of testing cycles, bug open/closed statuses, and severity distributions.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Build', 'P040', 'Performance Test Status Report', 'Interim load test observations and response time tracking.');

-- Phase 6: Testing (P041 - P060)
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Testing', 'P041', 'Performance Test Summary Report', 'Final performance testing sign-off, summarizing throughput and resource usage under load.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Testing', 'P042', 'SIT Traceability Report', 'Traces System Integration Testing test cases back to technical specification items.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Testing', 'P043', 'Statement of Acceptance (SIT)', 'Formal sign-off indicating successful execution and closure of SIT phase.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Testing', 'P044', 'UAT Traceability Report', 'Traces User Acceptance Testing test cases back to business requirements.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Testing', 'P045', 'Statement of Acceptance (UAT)', 'Formal client sign-off indicating successful execution and completion of UAT.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Testing', 'P046', 'Penetration Plan', 'Scope, schedule, and authorization for application penetration testing.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Testing', 'P047', 'Penetration Test Report', 'Identified security vulnerabilities from active white/black-box testing.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Testing', 'P048', 'Pre-Production Readiness Review (QAE Checklist)', 'Quality Assurance Engineering final readiness check sheet.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Testing', 'P049', 'Impact Analysis - Info Update', 'Post-SIT/UAT assessment of any design or code changes done during bug fixes.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Testing', 'P050', 'Application Security Assessment (AST) Reports for SIT (Veracode - SAST & SCA)', 'Veracode static scans of the compiled binary package prior to integration testing.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Testing', 'P051', 'Application Security Assessment (AST) Reports for SIT (DAST)', 'Dynamic security scanner logs of the staging/SIT target environment.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Testing', 'P052', 'Application Security Assessment (AST) Reports for SIT (ACS Container Scanning)', 'Container scanning logs verifying base image cleanliness in SIT.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Testing', 'P053', 'Application Security Testing Tracker (SIT)', 'Vulnerability fix statuses and tracker logs for the SIT cycle.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Testing', 'P054', 'Application Security Assessment (AST) Reports for UAT (Veracode - SAST & SCA)', 'Veracode static scan reports of final candidates prepared for UAT launch.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Testing', 'P055', 'Application Security Assessment (AST) Reports for UAT (DAST)', 'Dynamic web vulnerability scanner logs of the UAT site.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Testing', 'P056', 'Application Security Assessment (AST) Reports for UAT (ACS Container Scanning)', 'Container image security assessments on UAT container registries.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Testing', 'P057', 'Application Security Testing Tracker (UAT)', 'Vulnerability tracker focusing specifically on UAT execution blocks.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Testing', 'P058', 'Operational Readiness Checklist', 'Evaluates monitoring, alerting, logging, and operational alerts setup.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Testing', 'P059', 'Data Backup and Recovery Verification', 'Asserts back-up scripts function correctly and recovery time objectives are met.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Testing', 'P060', 'Disaster Recovery Testing Log', 'Records test scenario simulations for business continuity planning.');

-- Phase 7: Deployment (P061 - P074)
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Deployment', 'P061', 'Deployment Handover to Support/Operations/Maintenance', 'Standard procedures, contacts, escalation matrix, and handover notes.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Deployment', 'P062', 'Privileged Ops and User Action Audit Log Report / PRQ', 'Logs indicating privileged system usage setup and audit controls.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Deployment', 'P063', 'Deployment Release Notes', 'Features, fixes, dependencies, configuration changes, and rollback instructions for deployment.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Deployment', 'P064', 'ServiceNow Declare List', 'Registration list of all newly created configuration items in the enterprise CMDB.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Deployment', 'P065', 'Warranty CRQ', 'Change Request logged for monitoring and fixing post-deployment issues under warranty.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Deployment', 'P066', 'Vulnerability Assessment (VA) / PENT Report', 'Pre-live vulnerability scanning verification and penetration test clearance.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Deployment', 'P067', 'DR Plan', 'Active Disaster Recovery procedures, systems, data replication topologies, and switchover guides.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Deployment', 'P068', 'Implementation Plan', 'Chronological deployment tasks, owner assignments, and minute-by-minute checklists.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Deployment', 'P069', 'Deliver Process Runbook', 'Process guides, automated scripts, and parameters required for the production release.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Deployment', 'P070', 'PDC Meeting Deck (Post-Live)', 'Post-go-live PDC review and formal feedback compiled from stakeholders.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Deployment', 'P071', 'Post-Implementation Review (PIR) Report', 'Assesses deployment outcomes, benefits realization, and lessons learned.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Deployment', 'P072', 'Post-Issue and Risk Log', 'Issues and risks list captured post-live, tracking resolution and mitigation owners.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Deployment', 'P073', 'Operational Acceptance Report', 'Official sign-off by operations and support leads confirming system supportability.');
INSERT INTO sdm_deliverables (phase, doc_id, doc_title, doc_description) VALUES ('Deployment', 'P074', 'Project Closure Document', 'Formally terminates the project, releases resources, and archives project assets.');
