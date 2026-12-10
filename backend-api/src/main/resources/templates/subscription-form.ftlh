<#import "layout.ftlh" as layout>
<@layout.page title="Edit Subscription">

  <section class="page-section tight">
    <div class="container">
      <a href="/customers/${customerId?c}">&larr; Back to Dashboard</a>

      <div class="card form-card" style="margin-top:16px;">
        <h2>Edit your subscription</h2>
        <p style="color:var(--color-text-muted);">${subscription.planName!''} from ${subscription.plan.cookName!''}</p>

        <form method="post" action="/subscriptions/${subscription.id?c}" novalidate>
          <div class="form-group">
            <label for="servings">Servings per delivery</label>
            <input type="number" id="servings" name="servings" min="1" max="20" value="${(servings!1)?c}">
          </div>

          <div class="form-group">
            <label for="deliveryDay">Delivery day</label>
            <select id="deliveryDay" name="deliveryDay">
              <#list days as d>
                <option value="${d}" <#if (deliveryDay!'') == d>selected</#if>>${d}</option>
              </#list>
            </select>
          </div>

          <div class="form-group">
            <label for="notes">Notes for the cook</label>
            <textarea id="notes" name="notes" maxlength="500">${notes!''}</textarea>
          </div>

          <#if error??><p class="field-error">${error}</p></#if>

          <button type="submit" class="btn btn-primary btn-block">Save Changes</button>
        </form>
      </div>
    </div>
  </section>

</@layout.page>