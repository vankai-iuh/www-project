import { useBlocker } from "react-router";
import { Button } from "@/components/ui/button";
import { Dialog, DialogContent, DialogDescription, DialogFooter, DialogHeader, DialogTitle } from "@/components/ui/dialog";

/** Hỏi trước khi rời trang khi còn thay đổi chưa lưu (cùng cách với trình soạn gói suất). */
export function LeaveGuard({ dirty }: { dirty: boolean }) {
  const blocker = useBlocker(dirty);
  const blocked = blocker.state === "blocked";
  return (
    <Dialog open={blocked} onOpenChange={(o) => !o && blocked && blocker.reset()}>
      <DialogContent>
        <DialogHeader>
          <DialogTitle>Rời trang</DialogTitle>
          <DialogDescription>Bạn có thay đổi chưa lưu. Rời trang?</DialogDescription>
        </DialogHeader>
        <DialogFooter>
          <Button type="button" variant="outline" onClick={() => blocked && blocker.reset()}>Ở lại</Button>
          <Button type="button" onClick={() => blocked && blocker.proceed()}>Rời trang</Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  );
}
