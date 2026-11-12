<#-- Shared page layout. Use: <@l.page title="..." nav="provider">...</@l.page> after <#import "/layout.ftlh" as l> -->
<#macro page title nav="public">
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>${title} | MealShare</title>
  <link rel="stylesheet" href="/css/style.css" />
</head>
<body>

  <nav class="navbar">
    <div class="container">
      <a href="/" class="logo">Meal<span>Share</span></a>
      <#if nav == "provider">
      <ul class="nav-links">
        <li><a href="/provider/dashboard">Dashboard</a></li>
        <li><a href="/provider/profile">Profile</a></li>
        <li><a href="/provider/logout" class="pill">Log out</a></li>
      </ul>
      </#if>
    </div>
  </nav>

  <#nested>

  <footer>
    <p>MealShare - CSC 340</p>
  </footer>

</body>
</html>
</#macro>

<#-- Red messages for problems that are not tied to one field -->
<#macro formErrors>
  <#if globalErrors?? && globalErrors?has_content>
    <#list globalErrors as message>
      <p style="color:#b00020;">${message}</p>
    </#list>
  </#if>
</#macro>
