<#import "layout.ftlh" as layout>
<@layout.page title="Meal Plans">

  <section class="page-section tight">
    <div class="container">
      <div class="section-heading">
        <h1>Meal plans</h1>
        <p>Plans and subscriptions customers can sign up for. Hide a plan to stop new sign ups without affecting current subscribers.</p>
        <a href="/providers/${cookId?c}/plans/new" class="btn btn-primary btn-small">Create a plan</a>
      </div>

      <#if plans?size == 0>
        <div class="card">
          <h3>No plans yet</h3>
          <p>Create your first meal plan so customers can subscribe to it.</p>
        </div>
      <#else>
        <div class="grid grid-2">
          <#list plans as plan>
            <div class="card">
              <h3>${plan.name}</h3>
              <p>
                <#if plan.active>
                  <span class="tag">Visible to customers</span>
                <#else>
                  <span class="tag">Hidden</span>
                </#if>
              </p>
              <p style="font-weight:700; color:var(--color-primary); margin:0;">${plan.price} &middot; ${plan.frequency}</p>
              <p style="margin:4px 0;">${plan.meals} meals per delivery</p>
              <p style="color:var(--color-text-muted);">${plan.description}</p>
              <div class="tag-row">
                <#list plan.diets as d><span class="tag">${d}</span></#list>
              </div>
              <p style="font-size:0.9rem;">${plan.subscribers} active subscriber(s)</p>

              <div style="display:flex; gap:8px; flex-wrap:wrap;">
                <a href="/providers/${cookId?c}/plans/${plan.id}/edit" class="btn btn-outline btn-small">Edit</a>

                <#if plan.active>
                  <form method="post" action="/providers/${cookId?c}/plans/${plan.id}/deactivate">
                    <button type="submit" class="btn btn-outline btn-small">Hide</button>
                  </form>
                <#else>
                  <form method="post" action="/providers/${cookId?c}/plans/${plan.id}/activate">
                    <button type="submit" class="btn btn-outline btn-small">Show</button>
                  </form>
                </#if>

                <form method="post" action="/providers/${cookId?c}/plans/${plan.id}/delete"
                      onsubmit="return confirm('Delete this plan? This cannot be undone.');">
                  <button type="submit" class="btn btn-outline btn-small">Delete</button>
                </form>
              </div>
            </div>
          </#list>
        </div>
      </#if>
    </div>
  </section>

</@layout.page>
