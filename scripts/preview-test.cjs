// Run after sdkTests, with Playwright available on NODE_PATH.
const { chromium } = require('playwright')
const { pathToFileURL } = require('node:url')
const fs = require('node:fs')
const assert = require('node:assert/strict')
const expected = require('./discord-geometry.json')

async function test() {
  const b = await chromium.launch({executablePath:process.env.CHROMIUM || undefined})
  const page = await b.newPage()
  const errors = []
  // Only the explicit --media integration run may contact the test image host.
  const media = process.argv.includes('--media')
  const cdn = /^https:\/\/cdn\.discordapp\.com\/embed\/avatars\/[0-5]\.png$/
  let allowed = false
  await page.route(/^https?:/, route => allowed && cdn.test(route.request().url()) ? route.continue() : route.abort())
  page.on('pageerror', e => errors.push(e.message))
  page.on('request', r => { if (!/^(file|blob|data):/.test(r.url()) && !(allowed && cdn.test(r.url()))) errors.push(r.url()) })
  const folder = 'build/previews/'
  const metrics = {}
  try {
    for (const file of fs.readdirSync(folder).filter(f => f.endsWith('.html'))) {
      const mobile = file.includes('-mobile')
      const sample = expected[file.slice(0,7)]
      await page.setViewportSize({width:mobile ? 390 : sample || file==='TaskGuide.html' || file==='TaskFaq.html' ? 928 : 660, height:mobile ? 844 : 720})
      await page.goto(pathToFileURL(folder+file).href)
      await page.evaluate(() => document.fonts.ready)
      if(file.startsWith('Council')){
        const content=page.locator('.markup')
        const title=content.locator('blockquote h1')
        assert.equal(await title.innerText(),'🏛️ Государственный Совет Республики Капитолий')
        assert.equal(await title.locator('.unicodeEmoji').count(),1)
        assert.equal(await title.evaluate(el=>getComputedStyle(el).fontSize),'24px')
        assert.equal(await content.locator('blockquote h2').innerText(),'Повестка заседания')
        assert.deepEqual(await content.locator(':scope > ol > li > h2').allTextContents(),['Рассмотрение предложений','Голосование'])
        assert.equal(await content.locator(':scope > ol').count(),1)
        assert.equal(await content.locator('ul > li > h3').count(),2)
        assert.equal(await content.locator('blockquote ol li h3').innerText(),'Решение Совета')
      }
      if(file.startsWith('Schedule')){
        const stamps=page.locator('.markup time')
        assert.equal(await stamps.count(),10)
        assert.equal(await stamps.first().getAttribute('datetime'),'2026-11-06T14:20:00.000Z')
        assert.equal(await stamps.first().textContent(),await stamps.nth(1).textContent())
        assert.equal(await page.locator('.markup strong time').count(),1)
        assert.equal(await page.locator('.markup code').textContent(),'<t:1793974800:f>')
        assert.ok(await stamps.evaluateAll(nodes=>nodes.every(n=>n.title && !n.textContent.includes('<t:'))))
        const before=await stamps.last().textContent()
        await page.clock.setFixedTime(new Date(mobile?'2026-11-06T14:19:00Z':'2026-11-06T14:22:00Z'))
        await page.waitForFunction(old=>document.querySelector('time[data-seconds]').textContent!==old,before,{timeout:4000})
      }
      if (sample && media && await page.locator('.status button').count()) {
        allowed = true
        const count = await page.locator('.remote').count()
        await page.locator('.status button').click()
        await page.waitForFunction(()=>Array.from(document.querySelectorAll('.media img')).every(i=>i.complete))
        assert.equal(await page.locator('.media img').count(),count,file+' images')
        allowed = false
      }
      if (file.startsWith('Check06')) {
        const chooser = page.waitForEvent('filechooser')
        await page.locator('.file').click()
        await (await chooser).setFiles('examples/expedition.txt')
        assert.equal(await page.locator('.file small').innerText(),fs.statSync('examples/expedition.txt').size+' bytes')
      }
      if (sample && !mobile) {
        const key = file.slice(0,7)
        const rect = await page.locator('.components').boundingBox()
        const actual = [rect.width,rect.height].map(n=>Math.round(n*100)/100)
        const delta = actual.map((n,i)=>Math.round((n-sample[i])*100)/100)
        metrics[key] = {discord:sample,preview:actual,delta}
        console.log(key, actual, delta)
      }
      assert.deepEqual(errors, [])
      assert.equal(await page.locator('.status').count(),1,file)
      assert.equal(await page.locator('footer').count(),0)
      if (file.startsWith('Theme')) {
        const i = Number(file[5])
        assert.equal(await page.locator('main').evaluate(el=>getComputedStyle(el).backgroundColor),
          ['rgb(251, 251, 251)','rgb(54, 55, 62)','rgb(32, 32, 36)','rgb(0, 0, 0)'][i])
      }
      if(file==='Reference.html') {
        const dimensions = await page.locator('.box,.section,.thumb,.divider,.markup,.button').evaluateAll(nodes=>nodes.map(n=>[n.className,n.getBoundingClientRect().width,n.offsetHeight]))
        console.log(dimensions)
        assert.deepEqual(dimensions.map(x=>x[2]),[261,33,19,1,85,85,28,19,19,32,17])
      }
      assert.ok(await page.evaluate(()=>document.body.scrollWidth <= innerWidth),file)
      await page.screenshot({path:folder+file.replace('.html','.png'), fullPage:true})
      if (sample) {
        await page.locator('.components').screenshot({path:folder+file.replace('.html','-components.png')})
        if (file.startsWith('Check07')) {
          const width = (await page.locator('.folds').boundingBox()).width
          const toggle = page.locator('.trigger').first()
          assert.equal((await toggle.boundingBox()).height,34)
          assert.equal((await toggle.locator('.chevron').boundingBox()).width,18)
          assert.equal((await page.locator('.folds').boundingBox()).height,172)
          await toggle.click()
          assert.equal(await toggle.getAttribute('aria-expanded'),'false')
          assert.equal((await page.locator('.folds').boundingBox()).width,width)
          await page.getByText('Ночлег').click()
          assert.ok(await page.getByText('Северный лагерь').isVisible())
        } else if (file.startsWith('Check08')) {
          assert.equal(await page.locator('.launchIcon').count(),1)
          await page.getByRole('button',{name:'Дополнительные действия'}).click()
          assert.ok(await page.getByText('Новости').isVisible())
          assert.equal(await page.locator('.menuArrow').count(),2)
          await page.keyboard.press('Escape')
          assert.equal(await page.locator('.dropdown').count(),0)
        } else if (file.startsWith('Check09')) {
          assert.equal(await page.locator('.veil .spoiled').count(),1)
          await page.locator('.veil').click()
          assert.equal(await page.locator('.spoiled').count(),0)
          await page.locator('.inlineSpoiler').click()
          assert.ok(await page.getByText('полярная звезда').isVisible())
        }
      }
      if (file.startsWith('Menus')) {
        const embedded=file==='Menus-embedded.html'
        if(embedded)assert.equal(await page.title(),'dc-ready-7')
        const card=page.locator('.box')
        await page.mouse.move(1,1)
        const before=await page.screenshot()
        for(let i=0;i<3;i++) {
          await card.locator('.trigger').first().click()
          await card.locator('.trigger').first().click()
          await card.locator('.overflow').first().click()
          await card.locator('.overflow').first().click()
        }
        await page.mouse.move(1,1)
        await page.evaluate(()=>Promise.all(document.getAnimations().map(anim=>anim.finished)))
        assert.ok(before.equals(await page.screenshot()),'trails after collapse '+file)
        if(embedded)assert.match(await page.title(),/^dc-paint-7-\d+$/)
        const trigger=page.locator('.trigger'),dots=page.locator('.overflow')
        const menu=page.getByRole('menu')
        assert.equal(await page.locator('.box .folds').evaluate(el=>getComputedStyle(el).padding),'0px')
        await dots.first().click()
        assert.equal(await menu.getByRole('menuitem').count(),4)
        assert.ok(await menu.getByRole('menuitem',{name:'Добавить'}).isDisabled())
        await page.screenshot({path:folder+file.replace('.html','-open.png'),fullPage:true})
        await menu.getByText('Новости').click()
        assert.match(await page.getByRole('status').innerText(),/mai22/)
        await dots.first().click()
        await menu.getByText('Блог Discord').click()
        assert.match(await page.getByRole('status').innerText(),/discord\.com\/blog/)
        await trigger.last().press('Enter')
        for (const t of await trigger.all()) assert.equal(await t.getAttribute('aria-expanded'),'true')
        await dots.last().click()
        assert.ok(await menu.getByText('Показать на карте').isVisible())
        await page.keyboard.press('Escape')
        assert.equal(await menu.count(),0)
        await trigger.first().click()
        assert.equal(await trigger.last().getAttribute('aria-expanded'),'true')
        await dots.last().click()
        await dots.last().click()
        assert.equal(await menu.count(),0)
      }
      if (file.startsWith('Expedition')) {
        await page.locator('.select').first().click()
        await page.getByText('Старый лес',{exact:false}).click()
        assert.match(await page.locator('.select').first().innerText(),/Старый лес/)
        await page.getByRole('button',{name:'Дополнительные действия'}).click()
        await page.getByText('Поделиться').click()
        await page.locator('.trigger').click()
        await page.locator('.select').nth(1).click()
        await page.getByText('@Alex').click()
        assert.match(await page.locator('.select').nth(1).innerText(),/Alex/)
        await page.keyboard.press('Escape')
        assert.equal(await page.locator('.dropdown').count(),0)
        await page.locator('.select').nth(2).click()
        await page.getByText('@Игрок',{exact:true}).click()
        assert.match(await page.locator('.select').nth(2).innerText(),/Игрок/)
        await page.locator('.select').nth(3).click()
        await page.getByText('@Модератор',{exact:true}).click()
        assert.match(await page.locator('.select').nth(3).innerText(),/Модератор/)
        await page.locator('.select').last().click()
        assert.match(await page.locator('.dropdown').innerText(),/# новости/)
        assert.doesNotMatch(await page.locator('.dropdown').innerText(),/Голосовой/)
      }
      if(file.startsWith('TaskFaq')) {
        const groups=page.locator('.box > .folds')
        const triggers=page.locator('.trigger')
        const bullets=groups.last().locator('.markup ul')
        assert.equal(await groups.count(),3)
        assert.equal(await bullets.locator('li').count(),5)
        const verifyLines=async()=>{
          const layout=await groups.evaluateAll(nodes=>nodes.map((node,i)=>{
            const css=getComputedStyle(node)
            const y=node.querySelector('.trigger').getBoundingClientRect().top
            const gap=i?y-nodes[i-1].getBoundingClientRect().bottom:0
            return [css.borderTopWidth,css.borderTopStyle,gap]
          }))
          assert.deepEqual(layout,[['0px','none',0],['1px','solid',17],['1px','solid',17]])
        }
        await verifyLines()
        const geometry=await bullets.evaluate(ul=>{
          const rect=ul.parentElement.getBoundingClientRect()
          return [...ul.children].map(li=>{
            const r=li.getBoundingClientRect()
            return [r.left-rect.left,r.top-rect.top,r.height]
          })
        })
        const marker=await bullets.locator('li').first().evaluate(li=>{
          const dot=getComputedStyle(li,'::before')
          return [dot.width,dot.height,dot.borderRadius,dot.backgroundColor===getComputedStyle(li).color]
        })
        assert.deepEqual(marker,['5px','5px','50%',true])
        assert.equal(geometry[0][1],4)
        for(const [i,[indent,top,height]] of geometry.entries()){
          assert.equal(indent,16)
          assert.equal(height%19.25,0)
          if(i)assert.equal(top-geometry[i-1][1]-geometry[i-1][2],4)
        }
        const list=groups.last().locator('.markup')
        const last=geometry.at(-1)
        assert.equal((await list.boundingBox()).height,last[1]+last[2]+4)
        if(!mobile){
          assert.equal((await page.locator('.box').boundingBox()).width,600)
          await page.locator('.box').screenshot({path:folder+'FAQ-card.png'})
        }
        await triggers.nth(1).click()
        await verifyLines()
        await triggers.first().press('Enter')
        const mixed=groups.first().locator('.markup')
        assert.equal(await mixed.locator('ul > li').count(),2)
        assert.equal(await mixed.locator('ul + ol > li').count(),2)
        assert.equal(await mixed.locator('ul strong').innerText(),'Мои задачи')
        assert.equal(await mixed.locator('ul code').innerText(),'/задачи')
        await verifyLines()
      }
      if(file.startsWith('TaskGuide')) {
        const markup=page.locator('.markup')
        assert.equal(await markup.locator('blockquote .unicodeEmoji').innerText(),'📥')
        assert.equal(await markup.locator('blockquote strong').innerText(),'Выдача задачи')
        assert.equal(await markup.locator('ol li').count(),3)
        assert.equal(await markup.locator('ol code').innerText(),'/задачи')
        assert.match(await markup.locator('li').nth(1).innerText(),/от @неизвестный-пользователь\./)
        assert.match(await markup.locator('.unicodeEmoji').first().evaluate(el=>el.style.backgroundImage),/data:image\/png/)
        if (!mobile) {
          const card=await page.locator('.box').boundingBox()
          const quote=await markup.locator('blockquote').boundingBox()
          const last=await markup.locator('ol li').last().boundingBox()
          const code=await markup.locator('ol code').boundingBox()
          const emoji=await markup.locator('.unicodeEmoji').boundingBox()
          assert.equal(emoji.width,22)
          assert.equal(card.width,600)
          assert.ok(Math.abs(card.height-158)<=2 && Math.abs(quote.height-22)<=1,JSON.stringify(card))
          assert.ok(Math.abs(last.height-38.5)<=1 && Math.abs(code.x-last.x-37)<=3,JSON.stringify(code))
          await page.screenshot({path:folder+'TaskCard.png',clip:{x:card.x-9,y:card.y,width:622,height:Math.ceil(card.height)}})
        }
        assert.doesNotMatch(await markup.innerText(),/:inbox_tray:/)
      }
      if(file.startsWith('TaskActions')) {
        assert.match(await page.locator('.markup').innerText(),/📋 Задачи/)
        assert.match(await page.locator('.markup').innerText(),/Алиса/)
        assert.match(await page.locator('.button').innerText(),/✅ Принять/)
        await page.locator('.overflow').click()
        assert.match(await page.getByRole('menuitem').innerText(),/⏰ Отложить/)
        await page.keyboard.press('Escape')
        await page.locator('.select').click()
        await page.getByText('🔥 Срочный').click()
        assert.match(await page.locator('.select').innerText(),/🔥 Срочный/)
      }
      if(file.startsWith('TaskForm')) {
        assert.equal(await page.locator('.modalHeader h2').innerText(),'📝 Новая задача')
        assert.equal(await page.locator('.modalHeader .unicodeEmoji').innerText(),'📝')
        assert.equal(await page.locator('.markup .unicodeEmoji').first().innerText(),'👋🏽')
        assert.equal(await page.getByRole('textbox').getAttribute('placeholder'),'📝 Что предстоит сделать?')
      }
      if(file.startsWith('LocalFiles')) {
        const images=page.locator('.media img,.file img')
        assert.equal(await images.count(),3)
        await images.evaluateAll(nodes=>Promise.all(nodes.map(img=>img.decode())))
        assert.equal(await page.locator('.media button').count(),0)
        assert.equal(await page.locator('.file small').first().innerText(),'5 bytes')
        await page.locator('.veil').click()
        await page.locator('.file.hasImage').click()
        assert.equal(await page.locator('.file.zoomed').count(),1)
        assert.ok(await page.evaluate(()=>document.body.scrollWidth <= innerWidth),file+' zoom')
      }
      if(file.startsWith('Attachments')) {
        await page.locator('.veil').first().click()
        const chooser = page.waitForEvent('filechooser')
        await page.locator('.thumb button').click()
        await (await chooser).setFiles(folder+file.replace('.html','.png'))
        await page.locator('.thumb img').waitFor()
      }
      if(file.startsWith('TestFeedback')) {
        const short=page.getByRole('textbox',{name:'Сообщение'})
        const long=page.getByRole('textbox',{name:'Подробности'})
        if (!mobile) {
          const dimensions=await page.locator('.modal,.modalHeader,.notice,.field,.end button').evaluateAll(nodes=>nodes.map(n=>[n.offsetWidth,n.offsetHeight]))
          console.log('Modal',dimensions)
          await page.locator('.modal').screenshot({path:folder+'Feedback-form.png'})
          assert.deepEqual(dimensions,[[480,600],[478,80],[430,80],[430,72],[430,146],[430,68],[211,40],[211,40]])
        }
        assert.equal(await short.getAttribute('maxlength'),'1000')
        assert.equal(await long.getAttribute('maxlength'),'500')
        await short.fill('a'.repeat(1000))
        await short.press('x')
        assert.equal((await short.inputValue()).length,1000)
        assert.equal(await short.getAttribute('aria-invalid'),'false')
        await short.evaluate(n=>{n.value+='x';n.dispatchEvent(new Event('input'))})
        assert.match(await page.locator('.field').first().innerText(),/не более 1000/)
        if(!mobile)await page.locator('.modal').screenshot({path:folder+'Feedback-error.png'})
        await short.fill('')
        await page.getByText('Отправить',{exact:true}).click()
        assert.match(await page.locator('.field').first().innerText(),/обязательное поле/)
        await short.fill('Пример сообщения')
        await long.fill('Много строк\n'.repeat(16))
        assert.ok((await long.boundingBox()).height>90)
        await page.getByText('Отмена',{exact:true}).click()
        assert.equal(await short.inputValue(),'')
      }
      if(file.startsWith('Feedback')) {
        await page.getByPlaceholder('Имя в игре').fill('Луна')
        await page.getByText('Лекарь').click()
        assert.equal(await page.locator('input[type=radio]').nth(1).isChecked(),true)
        await page.locator('input[type=checkbox]').check()
        const picker=page.locator('.colorButton')
        assert.equal(await picker.textContent(),'#8695FF')
        await picker.click()
        const hex=page.getByLabel('HEX',{exact:true})
        assert.equal(await hex.inputValue(),'8695ff')
        await hex.fill('#d19245')
        assert.equal(await picker.textContent(),'#D19245')
        await page.locator('.spectrum').click({position:{x:110,y:75}})
        assert.match(await picker.textContent(),/^#(7F|80)6[23](3F|40)$/)
        await hex.press('Escape')
        assert.equal(await page.locator('.palette').count(),0)
        await page.getByText('Отправить').click()
        assert.ok(await page.getByText('Демо · данные не отправлены').isVisible())
      }
      if(file.startsWith('TeamColors')){
        await page.locator('.colorButton').last().click()
        const palette=page.locator('.palette')
        assert.deepEqual(await palette.evaluate(n=>[n.offsetWidth,n.offsetHeight]),[254,264])
        if(!mobile)await page.screenshot({path:folder+'TeamColors-open.png'})
        await page.keyboard.press('Escape')
        await page.getByRole('button',{name:'Очистить цвет'}).click()
        assert.equal(await page.locator('.colorButton').last().textContent(),'Выберите цвет')
      }
      if(file.startsWith('Settings')) {
        await page.locator('input[type=checkbox]').first().check()
        assert.equal(await page.locator('input:checked').count(),2)
        await page.locator('textarea').fill('Посмотреть маршрут')
        await page.locator('input[type=file]').setInputFiles(folder+file.replace('.html','.png'))
        assert.equal(await page.locator('input[type=file]').evaluate(el=>el.files.length),1)
      }
    }
    assert.equal(Object.keys(metrics).length,10)
    fs.writeFileSync('build/geometry.json',JSON.stringify(metrics,null,2))
    for (const [key,{delta}] of Object.entries(metrics)) {
      // Font metrics depend on available local fonts. Check the reference Linux setup separately.
      if (process.argv.includes('--compare')) {
        assert.ok(Math.abs(delta[0])<=6,key+' width drift '+delta[0])
        assert.ok(Math.abs(delta[1])<=1,key+' height drift '+delta[1])
      }
    }
    const themes=['Светлая','Пепельная','Тёмная','Оникс']
    const overview = `<!doctype html><meta charset="utf-8"><style>
      body {margin:0;display:grid;grid-template-columns:repeat(2,1fr);background:#16161a;gap:2px}
      iframe {display:block;width:100%;height:326px;border:0}
      h2 {margin:0;background:#29292f;color:#eee;font:500 14px/32px system-ui;padding-left:18px}
      </style>` + themes.map((t,i)=>`<section><h2>${t}</h2><iframe src="previews/Theme${i}.html"></iframe></section>`).join('')
    fs.writeFileSync('build/themes.html',overview)
    await page.setViewportSize({width:980,height:718})
    await page.goto(pathToFileURL('build/themes.html').href)
    assert.equal(page.frames().length,5)
    await page.screenshot({path:folder+'Themes.png'})
    if(process.argv.includes('--docs')||process.argv.includes('--modal-docs')) {
      const dir = 'build/doc-pages/'
      await page.setViewportSize({width:470,height:660})
      for (const file of fs.readdirSync(dir).filter(f => f.endsWith('.html'))) {
        if (process.argv.includes('--inputs') && !['short.html','paragraph.html'].includes(file)) continue
        await page.goto(pathToFileURL(dir+file).href)
        if(process.argv.includes('--modal-docs')&&!await page.locator('.modal').count())continue
        if(file==='color_picker.html'){await page.setViewportSize({width:470,height:900});await page.locator('.colorButton').click()}
        for(const target of await page.locator('.media:not(.spoiled) button').all()) {
          const picked = page.waitForEvent('filechooser')
          await target.click()
          const illustration = file==='media.html'?'A':file==='media_gallery.html'?'B':null
          await (await picked).setFiles(illustration?'build/gallery/fixtures/attachments/'+illustration+'.png':'src/main/resources/META-INF/pluginIcon.svg')
          await page.locator('.media img').evaluateAll(nodes=>Promise.all(nodes.map(img=>img.decode())))
        }
        if(['menu_action_item.html','overflow_menu.html','group.html'].includes(file))
          await page.getByRole('button',{name:'Дополнительные действия'}).click()
        if(file.endsWith('_select.html') || file==='option.html')
          await page.locator('.select').first().click()
        const modal = await page.locator('.modal').count() > 0
        const rect = await page.locator(modal?'.modal':'.components').boundingBox()
        assert.ok(rect.width>20 && rect.height>12, file+' empty illustration '+JSON.stringify(rect))
        const popup = await page.locator('.dropdown').boundingBox({timeout:100}).catch(()=>null)
        const x = Math.max(0, Math.min(rect.x, popup?.x??rect.x)-8)
        const y = Math.max(0, Math.min(rect.y,popup?.y??rect.y)-8)
        const width = Math.min(470,Math.max(rect.x+rect.width,(popup?.x??0)+(popup?.width??0))+8)-x
        const height = Math.max(rect.y+rect.height,(popup?.y??0)+(popup?.height??0))+8-y
        await page.screenshot({path:'src/main/resources/docs/'+file.replace('.html','.png'), clip:{x,y,width,height}})
      }
    }
    assert.deepEqual(errors,[])
    console.log('Desktop and mobile previews passed')
  } finally { await b.close() }
}
test().catch(e=>{console.error(e);process.exitCode=1})
