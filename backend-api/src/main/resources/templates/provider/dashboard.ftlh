<#import "/layout.ftlh" as l>
<@l.page title="Dashboard" nav="provider">

  <section class="page-section tight">
    <div class="container section-heading">
      <h1>Welcome back, ${cook.firstName!cook.name}</h1>
      <p>Here's a quick snapshot of your MealShare business.</p>
    </div>
  </section>

  <section class="page-section tight">
    <div class="container">

      <#-- Profile completeness nudge -->
      <#if !profileComplete>
        <div class="card" style="margin-bottom:24px;">
          <h3>Finish setting up your catering profile</h3>
          <p>Customers can't find you yet - add your description and cuisine tags to get listed.</p>
          <a href="/provider/profile" class="btn btn-accent">Complete profile</a>
        </div>
      </#if>

      <div class="grid grid-3" style="margin-bottom: 28px;">
        <div class="card">
          <p class="stat-number">${ratingText}</p>
          <p class="stat-label">Customer rating</p>
        </div>
        <div class="card">
          <p class="stat-number">${cuisineCount}</p>
          <p class="stat-label">Cuisines listed</p>
        </div>
        <div class="card">
          <p class="stat-number" style="font-size:1.4rem;">${joinedText}</p>
          <p class="stat-label">Member since</p>
        </div>
      </div>

      <div class="grid grid-2">
        <div class="card">
          <h3>Catering profile</h3>
          <p>Update your description, cuisine tags, and pricing so customers know what you offer.</p>
          <a href="/provider/profile" class="btn btn-outline">Edit profile</a>
        </div>
      </div>

    </div>
  </section>

</@l.page>
