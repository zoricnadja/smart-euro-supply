# SmartEuroSupply

## PostgreSQL
### Connecting pgAdmin to PostgreSQL (Troubleshooting)
If pgAdmin cannot connect to the PostgreSQL container, the issue is usually related to Docker networking.
pgAdmin and PostgreSQL must be on the same Docker network.
The following commands helped resolve the connection issue:
``` docker network connect smarteurosupply_app-network pgadmin-smarteurosupply ```
This command manually connects the pgadmin-smarteurosupply container to the same Docker network used by the application and PostgreSQL containers.
To verify that pgAdmin is connected to the correct network, run:
``` docker inspect pgadmin-smarteurosupply --format '{{json .NetworkSettings.Networks}}' ```
Make sure that smarteurosupply_app-network appears in the output.

---

### Loading initial data - cities and countries

1. Start the Application
First, ensure your database schema is created by starting the application:
``` docker-compose up -d ```
Wait for the application to fully start and create the database tables (check logs with docker-compose logs -f).
2. Copy the SQL Script to the Database Container
Copy the address-data.sql file to your PostgreSQL container:
``` docker cp address-data.sql db-smarteurosupply:/tmp/address-data.sql ```
Note: Replace db-smarteurosupply with your actual PostgreSQL container name if different. You can find your container name with:
``` docker ps ```
3. Execute the SQL Script
Run the script inside the PostgreSQL container:
``` docker exec -it db-smarteurosupply psql -U postgres -d db -f /tmp/address-data.sql ```
Note: Adjust the following if your setup is different:

-U postgres - replace postgres with your database username
-d db - replace db with your database name

4. Verify the Data
Check that the data was loaded successfully:
``` docker exec -it db-smarteurosupply psql -U postgres -d db -c "SELECT COUNT(*) FROM country;" ```
``` docker exec -it db-smarteurosupply psql -U postgres -d db -c "SELECT COUNT(*) FROM city;" ```
You should see:

37 countries
140+ cities

## Description
Let people know what your project can do specifically. Provide context and add a link to any reference visitors might be unfamiliar with. A list of Features or a Background subsection can also be added here. If there are alternatives to your project, this is a good place to list differentiating factors.

## Badges
On some READMEs, you may see small images that convey metadata, such as whether or not all the tests are passing for the project. You can use Shields to add some to your README. Many services also have instructions for adding a badge.

## Visuals
Depending on what you are making, it can be a good idea to include screenshots or even a video (you'll frequently see GIFs rather than actual videos). Tools like ttygif can help, but check out Asciinema for a more sophisticated method.

## Installation
Within a particular ecosystem, there may be a common way of installing things, such as using Yarn, NuGet, or Homebrew. However, consider the possibility that whoever is reading your README is a novice and would like more guidance. Listing specific steps helps remove ambiguity and gets people to using your project as quickly as possible. If it only runs in a specific context like a particular programming language version or operating system or has dependencies that have to be installed manually, also add a Requirements subsection.

## Usage
Use examples liberally, and show the expected output if you can. It's helpful to have inline the smallest example of usage that you can demonstrate, while providing links to more sophisticated examples if they are too long to reasonably include in the README.

## Support
Tell people where they can go to for help. It can be any combination of an issue tracker, a chat room, an email address, etc.

## Roadmap
If you have ideas for releases in the future, it is a good idea to list them in the README.

## Contributing
State if you are open to contributions and what your requirements are for accepting them.

For people who want to make changes to your project, it's helpful to have some documentation on how to get started. Perhaps there is a script that they should run or some environment variables that they need to set. Make these steps explicit. These instructions could also be useful to your future self.

You can also document commands to lint the code or run tests. These steps help to ensure high code quality and reduce the likelihood that the changes inadvertently break something. Having instructions for running tests is especially helpful if it requires external setup, such as starting a Selenium server for testing in a browser.

## Authors and acknowledgment
Show your appreciation to those who have contributed to the project.

## License
For open source projects, say how it is licensed.

## Project status
If you have run out of energy or time for your project, put a note at the top of the README saying that development has slowed down or stopped completely. Someone may choose to fork your project or volunteer to step in as a maintainer or owner, allowing your project to keep going. You can also make an explicit request for maintainers.
