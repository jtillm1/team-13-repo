<#import "layout.ftlh" as layout>
<@layout.page title="Cook Dashboard">

  <section class="page-section tight">
    <div class="container">
      <div class="section-heading">
        <h1>Welcome back, ${cook.name}</h1>
        <p>Here's a quick snapshot of your MealShare business.</p>
      </div>

      <#if !profileComplete>
        <div class="card" style="margin-bottom:24px;">
          <h3>Finish setting up your catering profile</h3>
          <p>Customers can't match with you yet. Add a description and your cuisine to get listed.</p>
          <a href="/providers/${cook.id?c}/edit" class="btn btn-accent">Complete profile</a>
        </div>
      </#if>

      <div class="grid grid-3" style="margin-bottom:28px;">
        <div class="card">
          <p style="font-size:2rem; font-weight:700; margin:0; color:var(--color-primary);">${activePlanCount}</p>
          <p style="margin:0; color:var(--color-text-muted);">Active meal plans</p>
        </div>
        <div class="card">
          <p style="font-size:2rem; font-weight:700; margin:0; color:var(--color-primary);">${subscriberCount}</p>
          <p style="margin:0; color:var(--color-text-muted);">Active subscribers</p>
        </div>
        <div class="card">
          <p style="font-size:2rem; font-weight:700; margin:0; color:var(--color-primary);">${newActivityCount}</p>
          <p style="margin:0; color:var(--color-text-muted);">New subscription changes</p>
        </div>
      </div>

      <div class="grid grid-2">
        <div class="card">
          <h3>Meal plans</h3>
          <p>Create the plans and subscriptions customers can sign up for, and change their prices.</p>
          <a href="/providers/${cook.id?c}/plans" class="btn btn-outline btn-small">Manage plans</a>
        </div>
        <div class="card">
          <h3>Subscribers</h3>
          <p>See who is subscribed, which day they want delivery, and who has cancelled.</p>
          <a href="/providers/${cook.id?c}/subscribers" class="btn btn-outline btn-small">View subscribers</a>
        </div>
        <div class="card">
          <h3>Orders</h3>
          <p>See one-time orders and mark them delivered.</p>
          <a href="/providers/${cook.id?c}/orders" class="btn btn-outline btn-small">View orders</a>
        </div>
        <div class="card">
          <h3>Reviews</h3>
          <p>Read what customers say and reply to their reviews.</p>
          <a href="/providers/${cook.id?c}/reviews" class="btn btn-outline btn-small">View reviews</a>
        </div>
        <div class="card">
          <h3>Activity</h3>
          <p>See when customers subscribe, change or cancel their subscriptions.</p>
          <a href="/providers/${cook.id?c}/activity" class="btn btn-outline btn-small">View activity</a>
        </div>
        <div class="card">
          <h3>Catering profile</h3>
          <p>Update your description, cuisine and dietary options so customers can find you.</p>
          <a href="/providers/${cook.id?c}/edit" class="btn btn-outline btn-small">Edit profile</a>
        </div>
      </div>
    </div>
  </section>

</@layout.page>
