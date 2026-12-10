<#import "layout.ftlh" as layout>
<@layout.page title="Leave a Review">

  <section class="page-section tight">
    <div class="container">
      <a href="/customers/${customerId?c}">&larr; Back to Dashboard</a>

      <div class="card form-card" style="margin-top:16px;">
        <h2>Rate your order</h2>
        <p style="color:var(--color-text-muted);">${order.plan.name} from ${order.plan.cookName}</p>

        <form method="post" action="/orders/${order.id?c}/review" novalidate>
          <div class="form-group">
            <label>Your rating</label>
            <div class="checkbox-row">
              <#list 1..5 as i>
                <label class="checkbox-pill"><input type="radio" name="rating" value="${i}"> ${i} &#9733;</label>
              </#list>
            </div>
          </div>

          <div class="form-group">
            <label for="comment">Your review</label>
            <textarea id="comment" name="comment" maxlength="1000" placeholder="Tell other customers what you thought...">${comment!''}</textarea>
          </div>

          <#if error??><p class="field-error">${error}</p></#if>

          <button type="submit" class="btn btn-primary btn-block">Submit Review</button>
        </form>
      </div>
    </div>
  </section>

</@layout.page>