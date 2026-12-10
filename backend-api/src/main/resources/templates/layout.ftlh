<#macro page title="MealShare">
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>${title!'MealShare'} | MealShare</title>
  <link rel="stylesheet" href="/css/style.css" />
</head>
<body>

  <section class="hero page-section">
    <div class="container">
      <h1>MealShare</h1>
      <p>Order home-cooked meals and meal plans from local cooks who match your cuisine and dietary preferences.</p>
      <div style="display:flex; gap:12px; margin-top:20px; flex-wrap:wrap;">
        <#if cookId??>
          <a href="/providers/${cookId?c}" class="btn btn-accent">Go to Dashboard</a>
        <#elseif customerId??>
          <li><a href="/customers/${customerId?c}">Dashboard</a></li>
          <li><a href="/customers/${customerId?c}/edit">Settings</a></li>
          <li><a href="/customers/logout">Log Out</a></li>
          <li class="pill">Hi, ${customerName!''}</li>
        <#else>
          <a href="/customers/new" class="btn btn-accent">Sign Up as a Customer</a>
          <a href="/customers/login" class="btn btn-outline-light">Log In</a>
          <a href="/providers/new" class="btn btn-outline-light">Sign Up as a Cook</a>
          <a href="/providers/login" class="btn btn-outline-light">Cook Log In</a>
        </#if>
      </div>
    </div>
  </section>

  <section class="page-section tight">
    <div class="container">
      <div class="section-heading">
        <h2>Meet a few of our cooks</h2>
        <p>Home cooks and caterers near you, rated by real customers.</p>
      </div>
      <#if featuredCooks?size == 0>
        <p>No cooks have joined yet.</p>
      <#else>
        <div class="grid grid-3">
          <#list featuredCooks as cook>
            <@layout.cookCard cook=cook />
          </#list>
        </div>
      </#if>
      <p style="margin-top:16px;"><a href="/browse-cooks">Browse all cooks &rarr;</a></p>
    </div>
  </section>

</@layout.page>
