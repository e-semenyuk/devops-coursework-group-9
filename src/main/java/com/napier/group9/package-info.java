/**
 * Population Reporting System for the SET09803 DevOps coursework.
 *
 * <p>The application is organised into several main responsibilities:</p>
 *
 * <ul>
 *   <li>Command classes validate command-line input and coordinate report generation.</li>
 *   <li>Repository classes execute database queries against the coursework world database.</li>
 *   <li>Formatter classes convert report data into readable command-line output.</li>
 *   <li>DatabaseConfig loads database connection settings from environment variables.</li>
 *   <li>App acts as the main entry point and routes requests to the appropriate report command.</li>
 * </ul>
 *
 * <p>User-supplied filters are handled through parameterised queries where required.
 * Database failures are converted into safe user-facing messages without exposing
 * credentials or sensitive connection details.</p>
 *
 * <p>Automated unit and integration tests verify query behaviour, command validation,
 * report formatting, database communication, and error handling.</p>
 */
package com.napier.group9;
